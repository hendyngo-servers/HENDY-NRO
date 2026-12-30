import React, { useState } from 'react';
import { Check, Copy, FolderOpen } from 'lucide-react';

interface BuildGuideViewProps {
  onOpenPath: (path: string) => void;
}

const LAYOUT_ROWS = [
  { entry: 'Hendy.sql', target: 'Hendy.sql', role: 'MySQL schema & seed data for accounts, players, maps, mobs, NPCs, items, skills, tasks, and clans' },
  { entry: 'build/', target: 'build/README.md', role: 'Apache Ant and NetBeans compiled class staging directory' },
  { entry: 'data/', target: 'data/config/server.properties', role: 'Fallback runtime server configuration and data root directory' },
  { entry: 'data/girlkun/', target: 'data/girlkun/girlkun.properties', role: 'Active Girlkun configuration (loaded first) plus 16 generated asset and template folders' },
  { entry: 'data/girlkun/girlkun.txt', target: 'data/girlkun/girlkun.txt', role: 'Overview manifest of all 16 Girlkun subdirectories and root data files' },
  { entry: 'data/girlkun/menunpc.txt', target: 'data/girlkun/menunpc.txt', role: 'NPC dialog menu index generated from npc_template and shop tables' },
  { entry: 'data/girlkun/reward.data', target: 'data/girlkun/reward.data', role: 'Consolidated starter, giftcode, lucky round, and mob loot rewards' },
  { entry: 'dist/', target: 'dist/README.md', role: 'Packaged runnable JAR output (dist/HENDY-NRO.jar) and copied runtime JARs' },
  { entry: 'lib/', target: 'lib/DEPENDENCIES.md', role: 'External JAR dependencies (MySQL Connector/J, HikariCP, Gson, SLF4J)' },
  { entry: 'log/', target: 'log/server.log', role: 'Runtime logs and audit records emitted by the game server' },
  { entry: 'nbproject/', target: 'nbproject/project.properties', role: 'NetBeans Ant project descriptors and classpath configuration' },
  { entry: 'out/', target: 'out/README.md', role: 'IntelliJ IDEA compiled output directory configured by CBRO.iml' },
  { entry: 'src/', target: 'src/server/ServerManager.java', role: 'Complete Java 17 server source code (consts, network, database, models, services, server)' },
  { entry: 'test/', target: 'test/ProtocolTestRunner.java', role: 'Dependency-free unit tests for binary messages, XOR symmetry, mob respawn, and movement clamping' },
  { entry: '.gitignore', target: '.gitignore', role: 'Excludes build artifacts, logs, local IDE files, and environment secrets' },
  { entry: 'build.xml', target: 'build.xml', role: 'Apache Ant targets: clean, compile, compile-tests, jar, run, and test' },
  { entry: 'CBRO.iml', target: 'CBRO.iml', role: 'IntelliJ IDEA Java module definition referencing src/, test/, lib/, and out/' },
  { entry: 'manifest.mf', target: 'manifest.mf', role: 'Executable JAR manifest pointing Main-Class to server.ServerManager' },
  { entry: 'README.md', target: 'README.md', role: 'Repository overview, setup instructions, and port configuration' },
  { entry: 'run.bat', target: 'run.bat', role: 'Windows Command Prompt launcher with JDK check and auto-build fallback' },
  { entry: 'run.ps1', target: 'run.ps1', role: 'PowerShell launcher with G1GC memory flags, -Rebuild, and -RunTests switches' },
];

const COMMANDS = [
  { label: 'Import MySQL Schema', cmd: 'mysql -u root -p < Hendy.sql' },
  { label: 'Build Runnable JAR (Apache Ant)', cmd: 'cd HENDY-NRO && ant clean jar' },
  { label: 'Run Unit Tests', cmd: 'cd HENDY-NRO && ant test' },
  { label: 'Start on Windows (CMD)', cmd: 'run.bat' },
  { label: 'Start on PowerShell (Custom Heap)', cmd: '.\\run.ps1 -MinMem 512M -MaxMem 2048M -Rebuild' },
];

export function BuildGuideView({ onOpenPath }: BuildGuideViewProps) {
  const [copiedCmd, setCopiedCmd] = useState<string | null>(null);

  const handleCopy = async (cmd: string) => {
    await navigator.clipboard.writeText(cmd);
    setCopiedCmd(cmd);
    setTimeout(() => setCopiedCmd(null), 1500);
  };

  return (
    <div className="flex-1 overflow-y-auto bg-white dark:bg-slate-950 p-6 space-y-8">
      <div className="max-w-5xl space-y-2 pb-4 border-b border-slate-200 dark:border-slate-800">
        <h2 className="text-lg font-display font-semibold text-slate-900 dark:text-white">
          Project Structure & Build Guide
        </h2>
        <p className="text-sm text-slate-600 dark:text-slate-400">
          Every directory and configuration file matches the requested HENDY-NRO diagram. Click any entry below to open it in the editor.
        </p>
      </div>

      <section className="max-w-5xl space-y-3">
        <h3 className="text-sm font-semibold text-slate-900 dark:text-white">
          Directory Blueprint
        </h3>
        <div className="overflow-x-auto border border-slate-200 dark:border-slate-800 rounded-md">
          <table className="w-full text-left text-[13px] border-collapse">
            <thead className="bg-slate-50 dark:bg-slate-900/80 text-xs font-medium text-slate-500 dark:text-slate-400">
              <tr className="border-b border-slate-200 dark:border-slate-800">
                <th className="py-2.5 px-4">Path</th>
                <th className="py-2.5 px-4">Responsibility</th>
                <th className="py-2.5 px-4 text-right">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-200 dark:divide-slate-800/80">
              {LAYOUT_ROWS.map((row) => (
                <tr key={row.entry} className="hover:bg-slate-50 dark:hover:bg-slate-900/40">
                  <td className="py-2 px-4 font-mono text-amber-700 dark:text-amber-400 whitespace-nowrap">
                    {row.entry}
                  </td>
                  <td className="py-2 px-4 text-slate-600 dark:text-slate-300">
                    {row.role}
                  </td>
                  <td className="py-2 px-4 text-right whitespace-nowrap">
                    <button
                      type="button"
                      onClick={() => onOpenPath(row.target)}
                      className="inline-flex items-center gap-1 text-xs font-medium text-slate-700 dark:text-slate-300 hover:text-amber-600 dark:hover:text-amber-400"
                    >
                      <FolderOpen className="h-3.5 w-3.5" />
                      <span>Open</span>
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>

      <section className="max-w-5xl space-y-3">
        <h3 className="text-sm font-semibold text-slate-900 dark:text-white">
          Build, Test & Run Commands
        </h3>
        <div className="space-y-2.5">
          {COMMANDS.map((item) => (
            <div
              key={item.label}
              className="flex flex-wrap items-center justify-between gap-3 px-4 py-3 border border-slate-200 dark:border-slate-800 rounded-md bg-slate-50/70 dark:bg-slate-900/40"
            >
              <div className="min-w-0">
                <div className="text-xs font-medium text-slate-500 dark:text-slate-400">
                  {item.label}
                </div>
                <code className="mt-0.5 block text-[13px] font-mono text-slate-900 dark:text-slate-100 break-all">
                  {item.cmd}
                </code>
              </div>
              <button
                type="button"
                onClick={() => handleCopy(item.cmd)}
                className="inline-flex items-center gap-1.5 px-3 py-1.5 text-xs font-medium rounded-md border border-slate-300 dark:border-slate-700 text-slate-700 dark:text-slate-200 hover:bg-slate-200/70 dark:hover:bg-slate-800 whitespace-nowrap shrink-0"
              >
                {copiedCmd === item.cmd ? (
                  <>
                    <Check className="h-3.5 w-3.5 text-emerald-500" />
                    <span>Copied</span>
                  </>
                ) : (
                  <>
                    <Copy className="h-3.5 w-3.5" />
                    <span>Copy</span>
                  </>
                )}
              </button>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
