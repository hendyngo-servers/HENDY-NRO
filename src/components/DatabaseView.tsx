import React, { useMemo, useState } from 'react';
import { ArrowUpRight, Search } from 'lucide-react';
import type { SchemaResponse } from '../types';
import { HighlightedCode } from '../utils/syntax';

interface DatabaseViewProps {
  schema: SchemaResponse | null;
  loading: boolean;
  onJumpToSqlLine: (line: number) => void;
}

export function DatabaseView({ schema, loading, onJumpToSqlLine }: DatabaseViewProps) {
  const [selectedTableName, setSelectedTableName] = useState<string>('account');
  const [filter, setFilter] = useState('');

  const tables = useMemo(() => {
    const list = schema?.tables ?? [];
    const q = filter.trim().toLowerCase();
    if (!q) return list;
    return list.filter(
      (t) =>
        t.name.toLowerCase().includes(q) ||
        t.columns.some((c) => c.name.toLowerCase().includes(q))
    );
  }, [schema, filter]);

  const activeTable = useMemo(() => {
    return tables.find((t) => t.name === selectedTableName) ?? tables[0] ?? null;
  }, [tables, selectedTableName]);

  if (loading) {
    return (
      <div className="p-8 space-y-4">
        <div className="h-6 w-56 rounded bg-slate-200 dark:bg-slate-800 animate-pulse" />
        <div className="h-64 w-full rounded bg-slate-100 dark:bg-slate-900 animate-pulse" />
      </div>
    );
  }

  if (!schema) {
    return (
      <div className="p-10 text-center text-sm text-slate-500 dark:text-slate-400">
        Unable to load Hendy.sql schema.
      </div>
    );
  }

  const totalColumns = schema.tables.reduce((acc, t) => acc + t.columns.length, 0);
  const totalSeeds = schema.tables.reduce((acc, t) => acc + t.seedRows, 0);

  return (
    <div className="flex-1 flex flex-col min-h-0 overflow-hidden bg-white dark:bg-slate-950">
      <div className="px-6 py-4 border-b border-slate-200 dark:border-slate-800 flex flex-wrap items-end justify-between gap-4">
        <div>
          <h2 className="text-lg font-display font-semibold text-slate-900 dark:text-white">
            Hendy.sql Schema Browser
          </h2>
          <p className="mt-0.5 text-xs text-slate-500 dark:text-slate-400 tabular-nums">
            <span>{schema.database}</span>
            <span className="mx-2" aria-hidden="true">·</span>
            <span>{schema.engine}</span>
            <span className="mx-2" aria-hidden="true">·</span>
            <span>{schema.tables.length} tables</span>
            <span className="mx-2" aria-hidden="true">·</span>
            <span>{totalColumns} columns</span>
            <span className="mx-2" aria-hidden="true">·</span>
            <span>{totalSeeds} seed rows</span>
          </p>
        </div>

        <button
          type="button"
          onClick={() => onJumpToSqlLine(activeTable?.startLine ?? 1)}
          className="inline-flex items-center gap-1.5 px-3 py-1.5 text-xs font-medium rounded-md border border-slate-300 dark:border-slate-700 text-slate-700 dark:text-slate-200 hover:bg-slate-100 dark:hover:bg-slate-800 whitespace-nowrap shrink-0"
        >
          <span>Open Hendy.sql</span>
          <ArrowUpRight className="h-3.5 w-3.5" />
        </button>
      </div>

      <div className="flex-1 flex flex-col lg:flex-row min-h-0 overflow-hidden">
        <div className="w-full lg:w-[272px] shrink-0 border-b lg:border-b-0 lg:border-r border-slate-200 dark:border-slate-800 bg-slate-100/60 dark:bg-slate-900/50 flex flex-col min-h-0">
          <div className="p-3 border-b border-slate-200 dark:border-slate-800">
            <div className="relative">
              <Search className="pointer-events-none absolute left-2.5 top-1/2 h-3.5 w-3.5 -translate-y-1/2 text-slate-400" />
              <input
                type="text"
                value={filter}
                onChange={(e) => setFilter(e.target.value)}
                placeholder="Filter tables or columns..."
                className="w-full rounded-md border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-950 pl-8 pr-3 py-1.5 text-xs text-slate-900 dark:text-slate-100 placeholder:text-slate-400 focus:outline-none focus:ring-2 focus:ring-amber-500/50"
              />
            </div>
          </div>

          <div className="flex-1 overflow-y-auto py-1 max-h-56 lg:max-h-none">
            {tables.map((table) => {
              const active = activeTable?.name === table.name;
              return (
                <button
                  key={table.name}
                  type="button"
                  onClick={() => setSelectedTableName(table.name)}
                  className={`flex w-full items-center justify-between gap-2 px-3.5 py-2 text-left text-[13px] transition-colors ${
                    active
                      ? 'bg-amber-500/15 text-slate-950 dark:text-white font-medium'
                      : 'text-slate-700 dark:text-slate-300 hover:bg-slate-200/70 dark:hover:bg-slate-800/60'
                  }`}
                >
                  <span className="font-mono truncate">{table.name}</span>
                  <span className="text-[11px] font-mono text-slate-400 dark:text-slate-500 tabular-nums shrink-0">
                    {table.columns.length} cols
                  </span>
                </button>
              );
            })}
          </div>
        </div>

        <div className="flex-1 overflow-y-auto p-6 space-y-6">
          {activeTable ? (
            <>
              <div className="flex flex-wrap items-center justify-between gap-3 pb-4 border-b border-slate-200 dark:border-slate-800">
                <div>
                  <h3 className="text-base font-mono font-semibold text-slate-900 dark:text-white">
                    {activeTable.name}
                  </h3>
                  <p className="mt-0.5 text-xs text-slate-500 dark:text-slate-400 tabular-nums">
                    Line {activeTable.startLine} · {activeTable.columns.length} columns · {activeTable.seedRows} seed rows
                    {activeTable.indexes.length > 0 ? ` · ${activeTable.indexes.length} indexes` : ''}
                  </p>
                </div>
                <button
                  type="button"
                  onClick={() => onJumpToSqlLine(activeTable.startLine)}
                  className="text-xs font-medium text-amber-700 dark:text-amber-400 hover:underline whitespace-nowrap shrink-0"
                >
                  Jump to line {activeTable.startLine}
                </button>
              </div>

              <div className="overflow-x-auto border border-slate-200 dark:border-slate-800 rounded-md">
                <table className="w-full text-left text-[13px] border-collapse">
                  <thead className="bg-slate-50 dark:bg-slate-900/80 text-xs font-medium text-slate-500 dark:text-slate-400">
                    <tr className="border-b border-slate-200 dark:border-slate-800">
                      <th className="py-2.5 px-4">Column</th>
                      <th className="py-2.5 px-4">Type & Constraints</th>
                      <th className="py-2.5 px-4 text-right">Key</th>
                      <th className="py-2.5 px-4 text-right">Nullable</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-200 dark:divide-slate-800/80">
                    {activeTable.columns.map((col) => (
                      <tr key={col.name} className="hover:bg-slate-50 dark:hover:bg-slate-900/40">
                        <td className="py-2 px-4 font-mono text-slate-900 dark:text-slate-100 whitespace-nowrap">
                          {col.name}
                        </td>
                        <td className="py-2 px-4 font-mono text-xs text-slate-600 dark:text-slate-300">
                          {col.definition}
                        </td>
                        <td className="py-2 px-4 text-right text-xs font-mono text-amber-700 dark:text-amber-400 whitespace-nowrap">
                          {col.isPrimary ? 'PK' : '—'}
                        </td>
                        <td className="py-2 px-4 text-right text-xs text-slate-500 dark:text-slate-400 whitespace-nowrap">
                          {col.nullable ? 'Yes' : 'No'}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>

              {(activeTable.indexes.length > 0 || activeTable.foreignKeys.length > 0) && (
                <div className="space-y-2">
                  <h4 className="text-xs font-semibold text-slate-700 dark:text-slate-300">
                    Indexes & Constraints
                  </h4>
                  <div className="space-y-1 font-mono text-xs text-slate-600 dark:text-slate-400">
                    {activeTable.indexes.map((idx) => (
                      <div key={idx}>{idx}</div>
                    ))}
                    {activeTable.foreignKeys.map((fk) => (
                      <div key={fk} className="text-sky-700 dark:text-sky-400">{fk}</div>
                    ))}
                  </div>
                </div>
              )}

              <div className="space-y-2">
                <h4 className="text-xs font-semibold text-slate-700 dark:text-slate-300">
                  Definition Statement
                </h4>
                <div className="overflow-x-auto border border-slate-200 dark:border-slate-800 rounded-md py-2 bg-slate-50/70 dark:bg-slate-900/40">
                  <HighlightedCode code={activeTable.sql} language="sql" />
                </div>
              </div>
            </>
          ) : (
            <p className="text-sm text-slate-500">No table matches your filter.</p>
          )}
        </div>
      </div>
    </div>
  );
}
