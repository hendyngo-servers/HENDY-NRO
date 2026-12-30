import React, { useCallback, useEffect, useState } from 'react';
import { Download, Moon, Sun } from 'lucide-react';
import type { ActiveTab, FilePayload, ProjectStats, SchemaResponse, SearchHit, TreeNode } from './types';
import { FileTreeSidebar } from './components/FileTreeSidebar';
import { CodeWorkbench } from './components/CodeWorkbench';
import { DatabaseView } from './components/DatabaseView';
import { ProtocolView } from './components/ProtocolView';
import { BuildGuideView } from './components/BuildGuideView';

export default function App() {
  const [activeTab, setActiveTab] = useState<ActiveTab>('source');
  const [darkMode, setDarkMode] = useState(true);
  const [tree, setTree] = useState<TreeNode[]>([]);
  const [stats, setStats] = useState<ProjectStats>({ files: 0, lines: 0, bytes: 0 });
  const [selectedPath, setSelectedPath] = useState<string>('src/server/ServerManager.java');
  const [file, setFile] = useState<FilePayload | null>(null);
  const [fileLoading, setFileLoading] = useState(false);
  const [highlightLine, setHighlightLine] = useState<number | null>(null);

  const [searchQuery, setSearchQuery] = useState('');
  const [searchHits, setSearchHits] = useState<SearchHit[]>([]);
  const [isSearching, setIsSearching] = useState(false);

  const [schema, setSchema] = useState<SchemaResponse | null>(null);
  const [schemaLoading, setSchemaLoading] = useState(false);
  const [errorBanner, setErrorBanner] = useState<string | null>(null);

  useEffect(() => {
    document.documentElement.classList.toggle('dark', darkMode);
  }, [darkMode]);

  const loadTree = useCallback(async () => {
    try {
      const res = await fetch('/api/tree');
      if (!res.ok) throw new Error('Failed to load project tree.');
      const data = await res.json();
      setTree(data.tree || []);
      setStats(data.stats || { files: 0, lines: 0, bytes: 0 });
    } catch (err) {
      setErrorBanner((err as Error).message);
    }
  }, []);

  const loadFile = useCallback(async (relPath: string, line?: number) => {
    setSelectedPath(relPath);
    setHighlightLine(line ?? null);
    setFileLoading(true);
    setErrorBanner(null);
    try {
      const res = await fetch(`/api/file?path=${encodeURIComponent(relPath)}`);
      if (!res.ok) throw new Error(`Could not open ${relPath}`);
      const payload: FilePayload = await res.json();
      setFile(payload);
    } catch (err) {
      setErrorBanner((err as Error).message);
      setFile(null);
    } finally {
      setFileLoading(false);
    }
  }, []);

  const loadSchema = useCallback(async () => {
    setSchemaLoading(true);
    try {
      const res = await fetch('/api/schema');
      if (!res.ok) throw new Error('Failed to parse Hendy.sql');
      const data: SchemaResponse = await res.json();
      setSchema(data);
    } catch (err) {
      setErrorBanner((err as Error).message);
    } finally {
      setSchemaLoading(false);
    }
  }, []);

  useEffect(() => {
    loadTree();
    loadFile('src/server/ServerManager.java');
    loadSchema();
  }, [loadTree, loadFile, loadSchema]);

  useEffect(() => {
    const q = searchQuery.trim();
    if (q.length < 2) {
      setSearchHits([]);
      return;
    }
    const timer = setTimeout(async () => {
      setIsSearching(true);
      try {
        const res = await fetch(`/api/search?q=${encodeURIComponent(q)}`);
        if (res.ok) {
          const data = await res.json();
          setSearchHits(data.results || []);
        }
      } finally {
        setIsSearching(false);
      }
    }, 200);
    return () => clearTimeout(timer);
  }, [searchQuery]);

  const handleSaveFile = async (relPath: string, content: string) => {
    const res = await fetch('/api/file', {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ path: relPath, content }),
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({ error: 'Failed to save file.' }));
      setErrorBanner(err.error || 'Failed to save file.');
      return;
    }
    const updated = await res.json();
    setFile((prev) =>
      prev && prev.path === relPath
        ? { ...prev, content, size: updated.size, lines: updated.lines, updatedAt: updated.updatedAt }
        : prev
    );
    await loadTree();
    if (relPath === 'Hendy.sql') {
      await loadSchema();
    }
  };

  const handleCreateFile = async (relPath: string, type: 'file' | 'dir') => {
    const defaultContent =
      type === 'file' && relPath.endsWith('.java')
        ? `// HENDY-NRO source file\n`
        : '';
    const res = await fetch('/api/file', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ path: relPath, type, content: defaultContent }),
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({ error: 'Unable to create entry.' }));
      throw new Error(err.error || 'Unable to create entry.');
    }
    await loadTree();
    if (type === 'file') {
      await loadFile(relPath);
    }
  };

  const handleDeleteFile = async (relPath: string) => {
    const res = await fetch(`/api/file?path=${encodeURIComponent(relPath)}`, {
      method: 'DELETE',
    });
    if (!res.ok) {
      setErrorBanner(`Unable to delete ${relPath}`);
      return;
    }
    await loadTree();
    if (selectedPath === relPath) {
      setFile(null);
      setSelectedPath('');
    }
  };

  const openSourceAt = (relPath: string, line?: number) => {
    setActiveTab('source');
    loadFile(relPath, line);
  };

  const navItems: { id: ActiveTab; label: string }[] = [
    { id: 'source', label: 'Source Code' },
    { id: 'database', label: 'Database' },
    { id: 'protocol', label: 'Protocol' },
    { id: 'guide', label: 'Build Guide' },
  ];

  return (
    <div className="h-screen flex flex-col bg-slate-50 dark:bg-slate-950 text-slate-900 dark:text-slate-100 overflow-hidden">
      {/* Strict 3-zone Top Bar Contract */}
      <header className="h-14 shrink-0 flex items-center justify-between gap-8 px-6 border-b border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-950">
        <a
          href="#top"
          onClick={(e) => {
            e.preventDefault();
            setActiveTab('source');
          }}
          className="font-display text-lg font-bold tracking-tight text-slate-900 dark:text-white whitespace-nowrap shrink-0"
        >
          HENDY-NRO
        </a>

        <nav className="hidden md:flex items-center gap-6 text-sm font-medium">
          {navItems.map((item) => {
            const active = activeTab === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => setActiveTab(item.id)}
                className={`py-1 transition-colors whitespace-nowrap shrink-0 border-b-2 ${
                  active
                    ? 'border-amber-600 dark:border-amber-400 text-slate-950 dark:text-white'
                    : 'border-transparent text-slate-500 dark:text-slate-400 hover:text-slate-900 dark:hover:text-white'
                }`}
              >
                {item.label}
              </button>
            );
          })}
        </nav>

        <div className="flex items-center shrink-0">
          <a
            href="/api/download-zip"
            download="HENDY-NRO.zip"
            className="inline-flex items-center gap-2 px-4 py-2 text-xs font-medium rounded-md bg-amber-600 hover:bg-amber-500 text-white transition-colors whitespace-nowrap shrink-0"
          >
            <Download className="h-3.5 w-3.5" />
            <span>Download ZIP</span>
          </a>
        </div>
      </header>

      {/* Secondary Workspace Context Bar (mobile nav + stats + theme switch) */}
      <div className="shrink-0 flex flex-wrap items-center justify-between gap-3 px-6 py-2 border-b border-slate-200 dark:border-slate-800 bg-slate-50 dark:bg-slate-900/50 text-xs">
        <div className="flex items-center gap-4 overflow-x-auto">
          <div className="flex md:hidden items-center gap-3">
            {navItems.map((item) => (
              <button
                key={item.id}
                type="button"
                onClick={() => setActiveTab(item.id)}
                className={`whitespace-nowrap shrink-0 font-medium ${
                  activeTab === item.id
                    ? 'text-amber-600 dark:text-amber-400'
                    : 'text-slate-500 dark:text-slate-400'
                }`}
              >
                {item.label}
              </button>
            ))}
          </div>
          <div className="hidden md:flex items-center gap-2 text-slate-500 dark:text-slate-400 tabular-nums">
            <span>Java 17 Game Server</span>
            <span aria-hidden="true">·</span>
            <span>{stats.files} files</span>
            <span aria-hidden="true">·</span>
            <span>{stats.lines.toLocaleString()} lines</span>
            <span aria-hidden="true">·</span>
            <span>{(stats.bytes / 1024).toFixed(1)} KB</span>
          </div>
        </div>

        <button
          type="button"
          onClick={() => setDarkMode((v) => !v)}
          className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-md text-slate-600 dark:text-slate-300 hover:bg-slate-200 dark:hover:bg-slate-800 transition-colors whitespace-nowrap shrink-0"
          aria-label="Toggle light or dark theme"
        >
          {darkMode ? <Sun className="h-3.5 w-3.5" /> : <Moon className="h-3.5 w-3.5" />}
          <span>{darkMode ? 'Light' : 'Dark'}</span>
        </button>
      </div>

      {errorBanner && (
        <div className="px-6 py-2 bg-rose-500/10 border-b border-rose-500/30 flex items-center justify-between text-xs text-rose-700 dark:text-rose-300">
          <span>{errorBanner}</span>
          <button type="button" onClick={() => setErrorBanner(null)} className="underline ml-4">
            Dismiss
          </button>
        </div>
      )}

      {/* Main Content Area */}
      <main className="flex-1 flex flex-col lg:flex-row min-h-0 overflow-hidden">
        {activeTab === 'source' && (
          <>
            <FileTreeSidebar
              tree={tree}
              selectedPath={selectedPath}
              onSelectFile={(p, line) => loadFile(p, line)}
              onCreateFile={handleCreateFile}
              searchHits={searchHits}
              searchQuery={searchQuery}
              onSearchChange={setSearchQuery}
              isSearching={isSearching}
            />
            <CodeWorkbench
              file={file}
              loading={fileLoading}
              highlightLine={highlightLine}
              onSave={handleSaveFile}
              onDelete={handleDeleteFile}
            />
          </>
        )}

        {activeTab === 'database' && (
          <DatabaseView
            schema={schema}
            loading={schemaLoading}
            onJumpToSqlLine={(line) => openSourceAt('Hendy.sql', line)}
          />
        )}

        {activeTab === 'protocol' && <ProtocolView />}

        {activeTab === 'guide' && <BuildGuideView onOpenPath={(p) => openSourceAt(p)} />}
      </main>
    </div>
  );
}
