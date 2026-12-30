import express from 'express';
import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';
import JSZip from 'jszip';
import dotenv from 'dotenv';

dotenv.config();

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const PROJECT_ROOT = path.resolve(__dirname, 'HENDY-NRO');
const PORT = Number(process.env.PORT || 3000);
const isProduction = process.env.NODE_ENV === 'production';

interface TreeNode {
  name: string;
  path: string;
  type: 'dir' | 'file';
  size?: number;
  lines?: number;
  children?: TreeNode[];
}

interface SqlColumn {
  name: string;
  definition: string;
  nullable: boolean;
  isPrimary: boolean;
}

interface SqlTable {
  name: string;
  columns: SqlColumn[];
  indexes: string[];
  foreignKeys: string[];
  seedRows: number;
  startLine: number;
  sql: string;
}

function safeResolve(relPath: string): string | null {
  if (typeof relPath !== 'string' || relPath.includes('\0')) return null;
  const normalized = relPath.replace(/\\/g, '/').replace(/^\/+/, '');
  const resolved = path.resolve(PROJECT_ROOT, normalized);
  if (resolved !== PROJECT_ROOT && !resolved.startsWith(PROJECT_ROOT + path.sep)) {
    return null;
  }
  return resolved;
}

function countLines(text: string): number {
  if (!text) return 0;
  return text.split(/\r?\n/).length;
}

function buildTree(dir: string, relBase = ''): TreeNode[] {
  if (!fs.existsSync(dir)) return [];
  const entries = fs.readdirSync(dir, { withFileTypes: true });
  const nodes: TreeNode[] = entries.map((entry) => {
    const full = path.join(dir, entry.name);
    const rel = relBase ? `${relBase}/${entry.name}` : entry.name;
    if (entry.isDirectory()) {
      return {
        name: entry.name,
        path: rel,
        type: 'dir',
        children: buildTree(full, rel),
      };
    }
    const stat = fs.statSync(full);
    let lines = 0;
    try {
      const content = fs.readFileSync(full, 'utf8');
      lines = countLines(content);
    } catch {
      lines = 0;
    }
    return {
      name: entry.name,
      path: rel,
      type: 'file',
      size: stat.size,
      lines,
    };
  });

  return nodes.sort((a, b) => {
    if (a.type !== b.type) return a.type === 'dir' ? -1 : 1;
    return a.name.localeCompare(b.name);
  });
}

function collectFiles(dir: string, relBase = '', acc: { path: string; full: string }[] = []) {
  if (!fs.existsSync(dir)) return acc;
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name);
    const rel = relBase ? `${relBase}/${entry.name}` : entry.name;
    if (entry.isDirectory()) {
      collectFiles(full, rel, acc);
    } else {
      acc.push({ path: rel, full });
    }
  }
  return acc;
}

function parseSqlSchema(sqlText: string): SqlTable[] {
  const tables: SqlTable[] = [];
  const tableRegex = /CREATE TABLE `([^`]+)` \(([\s\S]*?)\) ENGINE=[^;]+;/g;
  let match: RegExpExecArray | null;

  while ((match = tableRegex.exec(sqlText)) !== null) {
    const name = match[1];
    const body = match[2];
    const startLine = sqlText.slice(0, match.index).split(/\r?\n/).length;
    const rawLines = body
      .split(/\r?\n/)
      .map((line) => line.trim().replace(/,$/, ''))
      .filter(Boolean);

    const columns: SqlColumn[] = [];
    const indexes: string[] = [];
    const foreignKeys: string[] = [];
    let primaryKeyCols: string[] = [];

    for (const line of rawLines) {
      if (line.startsWith('PRIMARY KEY')) {
        const pkMatch = line.match(/\(([^)]+)\)/);
        if (pkMatch) {
          primaryKeyCols = pkMatch[1].split(',').map((s) => s.replace(/`/g, '').trim());
        }
      } else if (line.startsWith('CONSTRAINT') || line.startsWith('FOREIGN KEY')) {
        foreignKeys.push(line);
      } else if (line.startsWith('UNIQUE KEY') || line.startsWith('KEY ')) {
        indexes.push(line);
      } else if (line.startsWith('`')) {
        const colMatch = line.match(/^`([^`]+)`\s+(.+)$/);
        if (colMatch) {
          const colName = colMatch[1];
          const definition = colMatch[2];
          columns.push({
            name: colName,
            definition,
            nullable: !/\bNOT NULL\b/i.test(definition),
            isPrimary: false,
          });
        }
      }
    }

    for (const col of columns) {
      col.isPrimary = primaryKeyCols.includes(col.name);
    }

    const insertRegex = new RegExp(`INSERT INTO \`${name}\`[\\s\\S]*?;`, 'g');
    let seedRows = 0;
    let insMatch: RegExpExecArray | null;
    while ((insMatch = insertRegex.exec(sqlText)) !== null) {
      const valuesIndex = insMatch[0].search(/VALUES\s*\(/i);
      if (valuesIndex >= 0) {
        const valuesPart = insMatch[0].slice(valuesIndex + 6);
        const rows = valuesPart.match(/\),\s*\(/g);
        seedRows += (rows ? rows.length : 0) + 1;
      }
    }

    tables.push({
      name,
      columns,
      indexes,
      foreignKeys,
      seedRows,
      startLine,
      sql: match[0],
    });
  }

  return tables;
}

function getFileLanguage(filePath: string): string {
  const ext = path.extname(filePath).toLowerCase();
  const base = path.basename(filePath).toLowerCase();
  if (ext === '.java') return 'java';
  if (ext === '.sql') return 'sql';
  if (ext === '.xml' || ext === '.iml') return 'xml';
  if (ext === '.json') return 'json';
  if (ext === '.md') return 'markdown';
  if (ext === '.bat') return 'batch';
  if (ext === '.ps1') return 'powershell';
  if (ext === '.properties' || ext === '.mf' || base === '.gitignore') return 'properties';
  return 'text';
}

async function createServer() {
  const app = express();
  app.use(express.json({ limit: '2mb' }));

  app.get('/api/tree', (_req, res) => {
    try {
      const tree = buildTree(PROJECT_ROOT);
      let files = 0;
      let totalLines = 0;
      let totalBytes = 0;
      const accumulate = (nodes: TreeNode[]) => {
        for (const node of nodes) {
          if (node.type === 'dir') {
            if (node.children) accumulate(node.children);
          } else {
            files += 1;
            totalBytes += node.size || 0;
            totalLines += node.lines || 0;
          }
        }
      };
      accumulate(tree);
      res.json({
        rootName: 'HENDY-NRO',
        tree,
        stats: {
          files,
          lines: totalLines,
          bytes: totalBytes,
        },
      });
    } catch (err) {
      res.status(500).json({ error: (err as Error).message });
    }
  });

  app.get('/api/file', (req, res) => {
    const rel = String(req.query.path || '');
    const full = safeResolve(rel);
    if (!full || !fs.existsSync(full) || fs.statSync(full).isDirectory()) {
      res.status(404).json({ error: 'File not found.' });
      return;
    }
    try {
      const content = fs.readFileSync(full, 'utf8');
      const stat = fs.statSync(full);
      res.json({
        path: rel.replace(/\\/g, '/'),
        content,
        size: stat.size,
        lines: countLines(content),
        updatedAt: stat.mtime.toISOString(),
        language: getFileLanguage(full),
      });
    } catch (err) {
      res.status(500).json({ error: (err as Error).message });
    }
  });

  app.put('/api/file', (req, res) => {
    const rel = String(req.body?.path || '');
    const content = typeof req.body?.content === 'string' ? req.body.content : null;
    if (!rel || content === null) {
      res.status(400).json({ error: 'path and content are required.' });
      return;
    }
    const full = safeResolve(rel);
    if (!full || full === PROJECT_ROOT) {
      res.status(400).json({ error: 'Invalid file path.' });
      return;
    }
    try {
      fs.mkdirSync(path.dirname(full), { recursive: true });
      fs.writeFileSync(full, content, 'utf8');
      const stat = fs.statSync(full);
      res.json({
        ok: true,
        path: rel.replace(/\\/g, '/'),
        size: stat.size,
        lines: countLines(content),
        updatedAt: stat.mtime.toISOString(),
      });
    } catch (err) {
      res.status(500).json({ error: (err as Error).message });
    }
  });

  app.post('/api/file', (req, res) => {
    const rel = String(req.body?.path || '').trim();
    const kind = req.body?.type === 'dir' ? 'dir' : 'file';
    const content = typeof req.body?.content === 'string' ? req.body.content : '';
    const full = safeResolve(rel);
    if (!rel || !full || full === PROJECT_ROOT) {
      res.status(400).json({ error: 'Invalid target path.' });
      return;
    }
    if (fs.existsSync(full)) {
      res.status(409).json({ error: 'An entry already exists at that path.' });
      return;
    }
    try {
      if (kind === 'dir') {
        fs.mkdirSync(full, { recursive: true });
      } else {
        fs.mkdirSync(path.dirname(full), { recursive: true });
        fs.writeFileSync(full, content, 'utf8');
      }
      res.status(201).json({ ok: true, path: rel.replace(/\\/g, '/'), type: kind });
    } catch (err) {
      res.status(500).json({ error: (err as Error).message });
    }
  });

  app.delete('/api/file', (req, res) => {
    const rel = String(req.query.path || '');
    const full = safeResolve(rel);
    if (!rel || !full || full === PROJECT_ROOT || !fs.existsSync(full)) {
      res.status(404).json({ error: 'Target not found.' });
      return;
    }
    try {
      fs.rmSync(full, { recursive: true, force: false });
      res.json({ ok: true, path: rel.replace(/\\/g, '/') });
    } catch (err) {
      res.status(500).json({ error: (err as Error).message });
    }
  });

  app.get('/api/search', (req, res) => {
    const query = String(req.query.q || '').trim().toLowerCase();
    if (!query) {
      res.json({ results: [] });
      return;
    }
    const results: { path: string; line: number; text: string }[] = [];
    for (const file of collectFiles(PROJECT_ROOT)) {
      if (results.length >= 120) break;
      try {
        const text = fs.readFileSync(file.full, 'utf8');
        const lines = text.split(/\r?\n/);
        for (let i = 0; i < lines.length; i++) {
          if (lines[i].toLowerCase().includes(query)) {
            results.push({
              path: file.path,
              line: i + 1,
              text: lines[i].trim().slice(0, 160),
            });
            if (results.length >= 120) break;
          }
        }
      } catch {
        // skip unreadable files
      }
    }
    res.json({ results });
  });

  app.get('/api/schema', (_req, res) => {
    const sqlPath = path.join(PROJECT_ROOT, 'Hendy.sql');
    if (!fs.existsSync(sqlPath)) {
      res.status(404).json({ error: 'Hendy.sql not found.' });
      return;
    }
    const sql = fs.readFileSync(sqlPath, 'utf8');
    const dbMatch = sql.match(/Cơ sở dữ liệu:\s*`([^`]+)`/i) || sql.match(/USE\s+`([^`]+)`/i);
    const verMatch = sql.match(/Phiên bản máy phục vụ:\s*([^\r\n]+)/i);
    res.json({
      database: dbMatch ? dbMatch[1] : 'hendy',
      engine: verMatch ? `MariaDB ${verMatch[1].trim()}` : 'MariaDB 10.4+ / MySQL 8.0+',
      tables: parseSqlSchema(sql),
      rawSize: Buffer.byteLength(sql, 'utf8'),
      rawLines: countLines(sql),
    });
  });

  app.get('/api/download-zip', async (_req, res) => {
    try {
      const zip = new JSZip();
      const rootFolder = zip.folder('HENDY-NRO');
      if (!rootFolder) throw new Error('Unable to initialize ZIP archive.');
      for (const file of collectFiles(PROJECT_ROOT)) {
        const buffer = fs.readFileSync(file.full);
        rootFolder.file(file.path, buffer);
      }
      const out = await zip.generateAsync({ type: 'nodebuffer', compression: 'DEFLATE' });
      res.setHeader('Content-Type', 'application/zip');
      res.setHeader('Content-Disposition', 'attachment; filename="HENDY-NRO.zip"');
      res.send(out);
    } catch (err) {
      res.status(500).json({ error: (err as Error).message });
    }
  });

  if (!isProduction) {
    const { createServer: createViteServer } = await import('vite');
    const vite = await createViteServer({
      server: { middlewareMode: true },
      appType: 'spa',
    });
    app.use(vite.middlewares);
  } else {
    const distDir = path.resolve(__dirname, 'dist');
    app.use(express.static(distDir));
    app.get('*', (_req, res) => {
      res.sendFile(path.join(distDir, 'index.html'));
    });
  }

  app.listen(PORT, '0.0.0.0', () => {
    console.log(`HENDY-NRO Workbench running on http://localhost:${PORT}`);
  });
}

createServer().catch((err) => {
  console.error('Failed to start server:', err);
  process.exit(1);
});
