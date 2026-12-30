import React from 'react';

const JAVA_KEYWORDS = new Set([
  'package', 'import', 'public', 'private', 'protected', 'class', 'interface',
  'record', 'final', 'static', 'void', 'return', 'new', 'if', 'else', 'for',
  'while', 'switch', 'case', 'default', 'try', 'catch', 'finally', 'throw',
  'throws', 'implements', 'extends', 'this', 'super', 'volatile', 'transient',
  'synchronized', 'boolean', 'byte', 'short', 'int', 'long', 'float', 'double',
  'true', 'false', 'null', 'ignored'
]);

const SQL_KEYWORDS = new Set([
  'CREATE', 'DATABASE', 'IF', 'NOT', 'EXISTS', 'DEFAULT', 'CHARACTER', 'SET',
  'COLLATE', 'USE', 'DROP', 'TABLE', 'PRIMARY', 'KEY', 'UNIQUE', 'FOREIGN',
  'REFERENCES', 'ON', 'DELETE', 'CASCADE', 'UPDATE', 'CURRENT_TIMESTAMP',
  'AUTO_INCREMENT', 'NULL', 'COMMENT', 'ENGINE', 'CHARSET', 'INSERT', 'INTO',
  'VALUES', 'CONSTRAINT', 'INT', 'BIGINT', 'SMALLINT', 'TINYINT', 'VARCHAR',
  'TEXT', 'JSON', 'TIMESTAMP', 'SELECT', 'FROM', 'WHERE', 'LIMIT'
]);

function tokenizeLine(line: string, language: string): React.ReactNode[] {
  const trimmed = line.trimStart();

  if (language === 'java' && (trimmed.startsWith('//') || trimmed.startsWith('/*') || trimmed.startsWith('*') || trimmed.startsWith('*/'))) {
    return [<span key="c" className="text-slate-400 dark:text-slate-500 italic">{line}</span>];
  }
  if (language === 'sql' && trimmed.startsWith('--')) {
    return [<span key="c" className="text-slate-400 dark:text-slate-500 italic">{line}</span>];
  }
  if ((language === 'properties' || language === 'powershell') && trimmed.startsWith('#')) {
    return [<span key="c" className="text-slate-400 dark:text-slate-500 italic">{line}</span>];
  }
  if (language === 'xml') {
    const parts = line.split(/(<\/?[\w:.-]+|\/?>|="[^"]*")/g);
    return parts.map((part, idx) => {
      if (!part) return null;
      if (part.startsWith('="')) {
        return <span key={idx} className="text-emerald-700 dark:text-emerald-300">{part}</span>;
      }
      if (part.startsWith('<') || part === '>' || part === '/>') {
        return <span key={idx} className="text-sky-700 dark:text-sky-300">{part}</span>;
      }
      return <span key={idx}>{part}</span>;
    });
  }

  if (language === 'json') {
    const parts = line.split(/("(?:\\.|[^"\\])*"\s*:|"(?:\\.|[^"\\])*"|\b(?:true|false|null)\b|-?\d+(?:\.\d+)?)/g);
    return parts.map((part, idx) => {
      if (!part) return null;
      if (/^".*":$/.test(part.trim())) {
        return <span key={idx} className="text-sky-700 dark:text-sky-300">{part}</span>;
      }
      if (/^".*"$/.test(part)) {
        return <span key={idx} className="text-emerald-700 dark:text-emerald-300">{part}</span>;
      }
      if (/^(?:true|false|null)$/.test(part)) {
        return <span key={idx} className="text-amber-700 dark:text-amber-300 font-medium">{part}</span>;
      }
      if (/^-?\d/.test(part)) {
        return <span key={idx} className="text-amber-700 dark:text-amber-300">{part}</span>;
      }
      return <span key={idx}>{part}</span>;
    });
  }

  if (language === 'java' || language === 'sql') {
    const parts = line.split(/("(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*'|`[^`]+`|\b[A-Za-z_][A-Za-z0-9_]*\b|\b\d+L?\b)/g);
    const dict = language === 'java' ? JAVA_KEYWORDS : SQL_KEYWORDS;
    return parts.map((part, idx) => {
      if (!part) return null;
      if ((part.startsWith('"') && part.endsWith('"')) || (part.startsWith("'") && part.endsWith("'"))) {
        return <span key={idx} className="text-emerald-700 dark:text-emerald-300">{part}</span>;
      }
      if (part.startsWith('`') && part.endsWith('`')) {
        return <span key={idx} className="text-sky-700 dark:text-sky-300">{part}</span>;
      }
      if (/^\d+L?$/.test(part)) {
        return <span key={idx} className="text-amber-700 dark:text-amber-300">{part}</span>;
      }
      if (dict.has(language === 'sql' ? part.toUpperCase() : part)) {
        return <span key={idx} className="text-amber-700 dark:text-amber-400 font-medium">{part}</span>;
      }
      if (language === 'java' && /^[A-Z][A-Za-z0-9_]*$/.test(part)) {
        return <span key={idx} className="text-sky-700 dark:text-sky-300">{part}</span>;
      }
      return <span key={idx}>{part}</span>;
    });
  }

  if (language === 'properties') {
    const eq = line.indexOf('=');
    if (eq > 0) {
      return [
        <span key="k" className="text-sky-700 dark:text-sky-300">{line.slice(0, eq)}</span>,
        <span key="eq" className="text-slate-400">=</span>,
        <span key="v" className="text-emerald-700 dark:text-emerald-300">{line.slice(eq + 1)}</span>,
      ];
    }
  }

  return [<span key="t">{line}</span>];
}

export function HighlightedCode({
  code,
  language,
  highlightLine,
}: {
  code: string;
  language: string;
  highlightLine?: number | null;
}) {
  const allLines = code.split(/\r?\n/);
  const MAX_RENDER = 1200;
  let startIdx = 0;
  let endIdx = allLines.length;
  if (allLines.length > MAX_RENDER) {
    if (highlightLine && highlightLine > 0) {
      startIdx = Math.max(0, highlightLine - 150);
      endIdx = Math.min(allLines.length, startIdx + MAX_RENDER);
    } else {
      endIdx = MAX_RENDER;
    }
  }
  const visibleLines = allLines.slice(startIdx, endIdx);

  return (
    <div className="font-mono text-[13px] leading-6 select-text">
      {startIdx > 0 && (
        <div className="px-4 py-1.5 text-xs font-sans text-slate-500 dark:text-slate-400 border-b border-slate-200 dark:border-slate-800">
          Showing lines {startIdx + 1}–{endIdx} of {allLines.length.toLocaleString()} (large file preview)
        </div>
      )}
      {visibleLines.map((line, offset) => {
        const lineNum = startIdx + offset + 1;
        const isActive = highlightLine === lineNum;
        return (
          <div
            key={lineNum}
            id={`code-line-${lineNum}`}
            className={`flex px-4 transition-colors ${
              isActive
                ? 'bg-amber-500/15 text-slate-900 dark:text-slate-100'
                : 'hover:bg-slate-200/40 dark:hover:bg-slate-800/40'
            }`}
          >
            <span className="w-14 shrink-0 pr-4 text-right text-slate-400 dark:text-slate-600 select-none tabular-nums">
              {lineNum}
            </span>
            <span className="whitespace-pre text-slate-800 dark:text-slate-200">
              {line.length > 0 ? tokenizeLine(line, language) : '\u00A0'}
            </span>
          </div>
        );
      })}
      {endIdx < allLines.length && (
        <div className="px-4 py-2 text-xs font-sans text-slate-500 dark:text-slate-400 border-t border-slate-200 dark:border-slate-800">
          Preview truncated after {endIdx.toLocaleString()} of {allLines.length.toLocaleString()} lines. Download the file{language === 'sql' ? ' or use the Database tab to inspect all 51 tables' : ' to view the full contents'}.
        </div>
      )}
    </div>
  );
}
