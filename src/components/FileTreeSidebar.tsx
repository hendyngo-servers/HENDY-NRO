import React, { useMemo, useState } from 'react';
import {
  ChevronDown,
  ChevronRight,
  FileCode2,
  FileJson,
  FileText,
  Folder,
  FolderOpen,
  Database,
  Plus,
  Search,
  X,
} from 'lucide-react';
import type { SearchHit, TreeNode } from '../types';

interface FileTreeSidebarProps {
  tree: TreeNode[];
  selectedPath: string;
  onSelectFile: (path: string, line?: number) => void;
  onCreateFile: (path: string, type: 'file' | 'dir') => Promise<void>;
  searchHits: SearchHit[];
  searchQuery: string;
  onSearchChange: (q: string) => void;
  isSearching: boolean;
}

function getFileIcon(name: string) {
  const lower = name.toLowerCase();
  if (lower.endsWith('.java')) return <FileCode2 className="h-3.5 w-3.5 shrink-0 text-amber-600 dark:text-amber-400" />;
  if (lower.endsWith('.sql')) return <Database className="h-3.5 w-3.5 shrink-0 text-sky-600 dark:text-sky-400" />;
  if (lower.endsWith('.json')) return <FileJson className="h-3.5 w-3.5 shrink-0 text-emerald-600 dark:text-emerald-400" />;
  return <FileText className="h-3.5 w-3.5 shrink-0 text-slate-400 dark:text-slate-500" />;
}

export function FileTreeSidebar({
  tree,
  selectedPath,
  onSelectFile,
  onCreateFile,
  searchHits,
  searchQuery,
  onSearchChange,
  isSearching,
}: FileTreeSidebarProps) {
  const [expanded, setExpanded] = useState<Set<string>>(
    () => new Set(['src', 'src/consts', 'src/network', 'src/models', 'src/services', 'src/server', 'src/database', 'data', 'nbproject', 'test'])
  );
  const [creating, setCreating] = useState(false);
  const [newPath, setNewPath] = useState('');
  const [newType, setNewType] = useState<'file' | 'dir'>('file');
  const [createError, setCreateError] = useState('');

  const toggleDir = (dirPath: string) => {
    setExpanded((prev) => {
      const next = new Set(prev);
      if (next.has(dirPath)) next.delete(dirPath);
      else next.add(dirPath);
      return next;
    });
  };

  const handleCreateSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const trimmed = newPath.trim().replace(/^\/+/, '');
    if (!trimmed) {
      setCreateError('Enter a relative path inside HENDY-NRO.');
      return;
    }
    setCreateError('');
    try {
      await onCreateFile(trimmed, newType);
      setNewPath('');
      setCreating(false);
      const parts = trimmed.split('/');
      if (parts.length > 1) {
        setExpanded((prev) => {
          const next = new Set(prev);
          for (let i = 1; i < parts.length; i++) {
            next.add(parts.slice(0, i).join('/'));
          }
          return next;
        });
      }
    } catch (err) {
      setCreateError((err as Error).message);
    }
  };

  const filterTree = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    if (!q) return tree;
    const prune = (nodes: TreeNode[]): TreeNode[] =>
      nodes
        .map((node) => {
          if (node.type === 'file') {
            return node.path.toLowerCase().includes(q) ? node : null;
          }
          const filteredChildren = prune(node.children || []);
          if (filteredChildren.length > 0 || node.name.toLowerCase().includes(q)) {
            return { ...node, children: filteredChildren };
          }
          return null;
        })
        .filter((n): n is TreeNode => n !== null);
    return prune(tree);
  }, [tree, searchQuery]);

  const renderNode = (node: TreeNode, depth = 0) => {
    const isDir = node.type === 'dir';
    const isOpen = expanded.has(node.path) || searchQuery.trim().length > 0;
    const isSelected = selectedPath === node.path;

    return (
      <div key={node.path}>
        <button
          type="button"
          onClick={() => (isDir ? toggleDir(node.path) : onSelectFile(node.path))}
          style={{ paddingLeft: `${depth * 14 + 12}px` }}
          className={`flex w-full items-center gap-2 pr-3 py-1.5 text-left text-[13px] transition-colors ${
            isSelected
              ? 'bg-amber-500/15 text-slate-950 dark:text-white font-medium'
              : 'text-slate-700 dark:text-slate-300 hover:bg-slate-200/70 dark:hover:bg-slate-800/60'
          }`}
        >
          {isDir ? (
            <>
              {isOpen ? (
                <ChevronDown className="h-3.5 w-3.5 shrink-0 text-slate-400" />
              ) : (
                <ChevronRight className="h-3.5 w-3.5 shrink-0 text-slate-400" />
              )}
              {isOpen ? (
                <FolderOpen className="h-3.5 w-3.5 shrink-0 text-amber-600/90 dark:text-amber-400/90" />
              ) : (
                <Folder className="h-3.5 w-3.5 shrink-0 text-amber-600/80 dark:text-amber-400/80" />
              )}
            </>
          ) : (
            <>
              <span className="w-3.5 shrink-0" />
              {getFileIcon(node.name)}
            </>
          )}
          <span className="truncate flex-1">{node.name}</span>
          {!isDir && typeof node.lines === 'number' && (
            <span className="text-[11px] text-slate-400 dark:text-slate-500 font-mono tabular-nums shrink-0">
              {node.lines}
            </span>
          )}
        </button>
        {isDir && isOpen && node.children && (
          <div>{node.children.map((child) => renderNode(child, depth + 1))}</div>
        )}
      </div>
    );
  };

  return (
    <aside className="flex w-full lg:w-[272px] shrink-0 flex-col border-b lg:border-b-0 lg:border-r border-slate-200 dark:border-slate-800 bg-slate-100/70 dark:bg-slate-900/60 min-h-0">
      <div className="p-3 border-b border-slate-200 dark:border-slate-800 space-y-2.5">
        <div className="flex items-center justify-between gap-2">
          <span className="text-xs font-semibold tracking-tight text-slate-700 dark:text-slate-200">
            Project Explorer
          </span>
          <button
            type="button"
            onClick={() => setCreating((v) => !v)}
            className="inline-flex items-center gap-1 px-2 py-1 text-xs font-medium rounded-md text-slate-600 dark:text-slate-300 hover:bg-slate-200 dark:hover:bg-slate-800 transition-colors whitespace-nowrap shrink-0"
            title="New file or folder"
          >
            {creating ? <X className="h-3.5 w-3.5" /> : <Plus className="h-3.5 w-3.5" />}
            <span>{creating ? 'Cancel' : 'New'}</span>
          </button>
        </div>

        <div className="relative">
          <Search className="pointer-events-none absolute left-2.5 top-1/2 h-3.5 w-3.5 -translate-y-1/2 text-slate-400" />
          <input
            type="text"
            value={searchQuery}
            onChange={(e) => onSearchChange(e.target.value)}
            placeholder="Filter files or search code..."
            className="w-full rounded-md border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-950 pl-8 pr-7 py-1.5 text-xs text-slate-900 dark:text-slate-100 placeholder:text-slate-400 focus:outline-none focus:ring-2 focus:ring-amber-500/50"
          />
          {searchQuery && (
            <button
              type="button"
              onClick={() => onSearchChange('')}
              className="absolute right-2 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-700 dark:hover:text-slate-200"
              aria-label="Clear search"
            >
              <X className="h-3.5 w-3.5" />
            </button>
          )}
        </div>

        {creating && (
          <form onSubmit={handleCreateSubmit} className="space-y-2 pt-1">
            <div className="flex items-center gap-1 p-0.5 rounded-md bg-slate-200 dark:bg-slate-800">
              <button
                type="button"
                onClick={() => setNewType('file')}
                className={`flex-1 py-1 text-xs font-medium rounded transition-colors ${
                  newType === 'file'
                    ? 'bg-white dark:bg-slate-950 text-slate-900 dark:text-white shadow-sm'
                    : 'text-slate-600 dark:text-slate-400'
                }`}
              >
                File
              </button>
              <button
                type="button"
                onClick={() => setNewType('dir')}
                className={`flex-1 py-1 text-xs font-medium rounded transition-colors ${
                  newType === 'dir'
                    ? 'bg-white dark:bg-slate-950 text-slate-900 dark:text-white shadow-sm'
                    : 'text-slate-600 dark:text-slate-400'
                }`}
              >
                Folder
              </button>
            </div>
            <input
              type="text"
              value={newPath}
              onChange={(e) => setNewPath(e.target.value)}
              placeholder={newType === 'file' ? 'src/services/TradeService.java' : 'src/events'}
              className="w-full rounded-md border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-950 px-2.5 py-1.5 text-xs font-mono text-slate-900 dark:text-slate-100 focus:outline-none focus:ring-2 focus:ring-amber-500/50"
            />
            {createError && <p className="text-[11px] text-rose-600 dark:text-rose-400">{createError}</p>}
            <button
              type="submit"
              className="w-full rounded-md bg-amber-600 hover:bg-amber-500 py-1.5 text-xs font-medium text-white transition-colors"
            >
              Create {newType === 'file' ? 'File' : 'Folder'}
            </button>
          </form>
        )}
      </div>

      <div className="flex-1 overflow-y-auto py-1.5 max-h-[300px] lg:max-h-none">
        {searchQuery.trim().length > 0 && searchHits.length > 0 && (
          <div className="mb-2 border-b border-slate-200 dark:border-slate-800 pb-2">
            <div className="px-3 py-1 text-[11px] font-medium text-slate-500 dark:text-slate-400">
              {isSearching ? 'Searching...' : `${searchHits.length} content matches`}
            </div>
            <div className="max-h-48 overflow-y-auto">
              {searchHits.map((hit, i) => (
                <button
                  key={`${hit.path}:${hit.line}:${i}`}
                  type="button"
                  onClick={() => onSelectFile(hit.path, hit.line)}
                  className="w-full px-3 py-1.5 text-left hover:bg-slate-200/70 dark:hover:bg-slate-800/60 transition-colors"
                >
                  <div className="flex items-center justify-between gap-2 text-[11px] font-mono text-amber-700 dark:text-amber-400">
                    <span className="truncate">{hit.path}</span>
                    <span className="shrink-0 tabular-nums">:{hit.line}</span>
                  </div>
                  <div className="truncate text-[11px] font-mono text-slate-500 dark:text-slate-400">
                    {hit.text}
                  </div>
                </button>
              ))}
            </div>
          </div>
        )}

        {filterTree.length > 0 ? (
          filterTree.map((node) => renderNode(node, 0))
        ) : (
          <div className="px-3 py-6 text-center text-xs text-slate-500 dark:text-slate-400">
            No matching files found.
          </div>
        )}
      </div>
    </aside>
  );
}
