import React, { useEffect, useState } from 'react';
import {
  Check,
  Copy,
  Download,
  Edit3,
  Eye,
  RotateCcw,
  Save,
  Trash2,
} from 'lucide-react';
import type { FilePayload } from '../types';
import { HighlightedCode } from '../utils/syntax';

interface CodeWorkbenchProps {
  file: FilePayload | null;
  loading: boolean;
  highlightLine: number | null;
  onSave: (path: string, content: string) => Promise<void>;
  onDelete: (path: string) => Promise<void>;
}

function formatBytes(bytes: number): string {
  if (bytes < 1024) return `${bytes} B`;
  return `${(bytes / 1024).toFixed(1)} KB`;
}

export function CodeWorkbench({
  file,
  loading,
  highlightLine,
  onSave,
  onDelete,
}: CodeWorkbenchProps) {
  const [editing, setEditing] = useState(false);
  const [draft, setDraft] = useState('');
  const [saving, setSaving] = useState(false);
  const [copied, setCopied] = useState(false);
  const [saveNotice, setSaveNotice] = useState('');

  useEffect(() => {
    setDraft(file?.content ?? '');
    setEditing(false);
    setSaveNotice('');
  }, [file?.path, file?.content]);

  useEffect(() => {
    if (highlightLine && !editing) {
      const el = document.getElementById(`code-line-${highlightLine}`);
      el?.scrollIntoView({ block: 'center', behavior: 'smooth' });
    }
  }, [highlightLine, file?.path, editing]);

  const isDirty = file ? draft !== file.content : false;

  const handleSave = async () => {
    if (!file || !isDirty) return;
    setSaving(true);
    setSaveNotice('');
    try {
      await onSave(file.path, draft);
      setSaveNotice('Saved');
      setTimeout(() => setSaveNotice(''), 2000);
    } finally {
      setSaving(false);
    }
  };

  const handleCopy = async () => {
    if (!file) return;
    await navigator.clipboard.writeText(editing ? draft : file.content);
    setCopied(true);
    setTimeout(() => setCopied(false), 1600);
  };

  const handleDownloadSingle = () => {
    if (!file) return;
    const blob = new Blob([editing ? draft : file.content], { type: 'text/plain;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = file.path.split('/').pop() || 'file.txt';
    a.click();
    URL.revokeObjectURL(url);
  };

  if (loading) {
    return (
      <div className="flex-1 p-6 space-y-3 bg-white dark:bg-slate-950">
        <div className="h-5 w-48 rounded bg-slate-200 dark:bg-slate-800 animate-pulse" />
        <div className="h-4 w-full rounded bg-slate-100 dark:bg-slate-900 animate-pulse" />
        <div className="h-4 w-5/6 rounded bg-slate-100 dark:bg-slate-900 animate-pulse" />
        <div className="h-4 w-2/3 rounded bg-slate-100 dark:bg-slate-900 animate-pulse" />
      </div>
    );
  }

  if (!file) {
    return (
      <div className="flex-1 flex flex-col items-center justify-center p-10 text-center bg-white dark:bg-slate-950">
        <h2 className="text-base font-semibold text-slate-900 dark:text-slate-100">
          Select a source file to inspect
        </h2>
        <p className="mt-1.5 max-w-sm text-sm text-slate-500 dark:text-slate-400">
          Browse the HENDY-NRO project tree on the left to view, edit, save, or download individual Java, SQL, XML, and script files.
        </p>
      </div>
    );
  }

  return (
    <section className="flex-1 flex flex-col min-w-0 min-h-0 bg-white dark:bg-slate-950">
      <div className="flex flex-wrap items-center justify-between gap-3 px-4 py-2.5 border-b border-slate-200 dark:border-slate-800 bg-slate-50/70 dark:bg-slate-900/40">
        <div className="min-w-0">
          <div className="flex items-center gap-2 text-sm font-mono font-medium text-slate-900 dark:text-slate-100 truncate">
            <span className="text-slate-400 dark:text-slate-500">HENDY-NRO /</span>
            <span className="truncate">{file.path}</span>
            {isDirty && <span className="text-xs font-sans text-amber-600 dark:text-amber-400">Unsaved</span>}
          </div>
          <div className="mt-0.5 flex items-center gap-2 text-xs text-slate-500 dark:text-slate-400 tabular-nums">
            <span>{file.language.toUpperCase()}</span>
            <span aria-hidden="true">·</span>
            <span>{file.lines} lines</span>
            <span aria-hidden="true">·</span>
            <span>{formatBytes(file.size)}</span>
            {saveNotice && (
              <>
                <span aria-hidden="true">·</span>
                <span className="text-emerald-600 dark:text-emerald-400 font-medium">{saveNotice}</span>
              </>
            )}
          </div>
        </div>

        <div className="flex items-center gap-1.5 shrink-0">
          <div className="flex items-center p-0.5 rounded-md bg-slate-200/80 dark:bg-slate-800">
            <button
              type="button"
              onClick={() => setEditing(false)}
              className={`inline-flex items-center gap-1 px-2.5 py-1 text-xs font-medium rounded transition-colors whitespace-nowrap shrink-0 ${
                !editing
                  ? 'bg-white dark:bg-slate-950 text-slate-900 dark:text-white shadow-sm'
                  : 'text-slate-600 dark:text-slate-400 hover:text-slate-900 dark:hover:text-white'
              }`}
            >
              <Eye className="h-3.5 w-3.5" />
              <span>View</span>
            </button>
            <button
              type="button"
              onClick={() => setEditing(true)}
              className={`inline-flex items-center gap-1 px-2.5 py-1 text-xs font-medium rounded transition-colors whitespace-nowrap shrink-0 ${
                editing
                  ? 'bg-white dark:bg-slate-950 text-slate-900 dark:text-white shadow-sm'
                  : 'text-slate-600 dark:text-slate-400 hover:text-slate-900 dark:hover:text-white'
              }`}
            >
              <Edit3 className="h-3.5 w-3.5" />
              <span>Edit</span>
            </button>
          </div>

          {editing && isDirty && (
            <>
              <button
                type="button"
                onClick={() => setDraft(file.content)}
                className="inline-flex items-center gap-1 px-2.5 py-1.5 text-xs font-medium rounded-md border border-slate-300 dark:border-slate-700 text-slate-700 dark:text-slate-200 hover:bg-slate-100 dark:hover:bg-slate-800 whitespace-nowrap shrink-0"
              >
                <RotateCcw className="h-3.5 w-3.5" />
                <span>Revert</span>
              </button>
              <button
                type="button"
                disabled={saving}
                onClick={handleSave}
                className="inline-flex items-center gap-1 px-3 py-1.5 text-xs font-medium rounded-md bg-amber-600 hover:bg-amber-500 disabled:opacity-60 text-white whitespace-nowrap shrink-0"
              >
                <Save className="h-3.5 w-3.5" />
                <span>{saving ? 'Saving' : 'Save'}</span>
              </button>
            </>
          )}

          <button
            type="button"
            onClick={handleCopy}
            className="inline-flex items-center gap-1 px-2.5 py-1.5 text-xs font-medium rounded-md border border-slate-300 dark:border-slate-700 text-slate-700 dark:text-slate-200 hover:bg-slate-100 dark:hover:bg-slate-800 whitespace-nowrap shrink-0"
          >
            {copied ? <Check className="h-3.5 w-3.5 text-emerald-500" /> : <Copy className="h-3.5 w-3.5" />}
            <span>{copied ? 'Copied' : 'Copy'}</span>
          </button>
          <button
            type="button"
            onClick={handleDownloadSingle}
            className="inline-flex items-center gap-1 px-2.5 py-1.5 text-xs font-medium rounded-md border border-slate-300 dark:border-slate-700 text-slate-700 dark:text-slate-200 hover:bg-slate-100 dark:hover:bg-slate-800 whitespace-nowrap shrink-0"
            title="Download this file"
          >
            <Download className="h-3.5 w-3.5" />
            <span className="hidden sm:inline">File</span>
          </button>
          <button
            type="button"
            onClick={() => onDelete(file.path)}
            className="inline-flex items-center p-1.5 text-xs rounded-md border border-slate-300 dark:border-slate-700 text-slate-500 hover:text-rose-600 dark:hover:text-rose-400 hover:border-rose-400/60 transition-colors shrink-0"
            title="Delete file"
            aria-label="Delete file"
          >
            <Trash2 className="h-3.5 w-3.5" />
          </button>
        </div>
      </div>

      <div className="flex-1 overflow-auto min-h-0">
        {editing ? (
          <textarea
            value={draft}
            onChange={(e) => setDraft(e.target.value)}
            spellCheck={false}
            className="code-input w-full h-full min-h-[500px] p-4 bg-white dark:bg-slate-950 text-[13px] leading-6 text-slate-900 dark:text-slate-100 resize-none focus:outline-none"
          />
        ) : (
          <div className="py-3 overflow-x-auto">
            <HighlightedCode code={file.content} language={file.language} highlightLine={highlightLine} />
          </div>
        )}
      </div>
    </section>
  );
}
