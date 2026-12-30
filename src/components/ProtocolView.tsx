import React, { useMemo, useState } from 'react';
import { Lock, Play, Unlock, Trash2 } from 'lucide-react';
import { COMMAND_SPECS, SESSION_KEY, encodePacketFrame, formatHex } from '../utils/protocol';

interface TrafficEntry {
  id: number;
  time: string;
  direction: 'C → S' | 'S → C';
  cmdName: string;
  cmdId: number;
  summary: string;
  rawHex: string;
  wireHex: string;
  length: number;
}

function buildSimulatedReply(cmdId: number, values: Record<string, string>): { cmdName: string; cmdId: number; summary: string } {
  switch (cmdId) {
    case -27:
      return { cmdName: 'GET_SESSION_ID', cmdId: -27, summary: `Issued ${SESSION_KEY.length}-byte rotating XOR key` };
    case 0:
      return {
        cmdName: 'MAP_INFO',
        cmdId: -24,
        summary: `Authenticated "${values.username || 'tester01'}" → Aru Village (Zone 0, 300, 336)`,
      };
    case -7:
      return {
        cmdName: 'PLAYER_MOVE',
        cmdId: -7,
        summary: `Broadcast validated position (${Math.min(1152, Number(values.x) || 300)}, ${Math.min(432, Number(values.y) || 360)})`,
      };
    case -45:
      return {
        cmdName: 'MOB_HP_UPDATE',
        cmdId: -9,
        summary: `Mob #${values.mobInstanceId || '0'} took 14 damage (critical: false, HP remaining: 86/100)`,
      };
    case -20:
      return {
        cmdName: 'ITEM_MAP_REMOVE',
        cmdId: -21,
        summary: `Claimed ground drop #${values.dropId || '1'} → added Senzu Bean Lv1 to bag`,
      };
    case 32:
      return {
        cmdName: 'NPC_MENU',
        cmdId: 32,
        summary: Number(values.npcTemplateId) === 3 ? 'Capsule Merchant dialog opened (2 options)' : 'Village Elder dialog opened (2 options)',
      };
    default:
      return {
        cmdName: 'CHAT_MAP',
        cmdId: 44,
        summary: `Broadcasted "${(values.text || '').slice(0, 80)}" to Zone 0`,
      };
  }
}

export function ProtocolView() {
  const [selectedCmdId, setSelectedCmdId] = useState<number>(COMMAND_SPECS[1].id);
  const [keyText, setKeyText] = useState(SESSION_KEY);
  const [encryptWire, setEncryptWire] = useState(true);
  const [fieldValues, setFieldValues] = useState<Record<string, string>>(() => {
    const init: Record<string, string> = {};
    for (const spec of COMMAND_SPECS) {
      for (const f of spec.fields) {
        init[`${spec.id}:${f.label}`] = f.defaultValue;
      }
    }
    return init;
  });
  const [traffic, setTraffic] = useState<TrafficEntry[]>([]);

  const spec = useMemo(
    () => COMMAND_SPECS.find((c) => c.id === selectedCmdId) ?? COMMAND_SPECS[0],
    [selectedCmdId]
  );

  const encoded = useMemo(() => {
    const typedFields = spec.fields.map((f) => ({
      type: f.type,
      value: fieldValues[`${spec.id}:${f.label}`] ?? '',
    }));
    return encodePacketFrame(spec.id, typedFields, keyText, encryptWire);
  }, [spec, fieldValues, keyText, encryptWire]);

  const handleSendSimulated = () => {
    const now = new Date();
    const stamp = now.toTimeString().slice(0, 8);
    const currentValues: Record<string, string> = {};
    for (const f of spec.fields) {
      currentValues[f.label] = fieldValues[`${spec.id}:${f.label}`] ?? '';
    }
    const reply = buildSimulatedReply(spec.id, currentValues);
    const outEntry: TrafficEntry = {
      id: Date.now(),
      time: stamp,
      direction: 'C → S',
      cmdName: spec.name,
      cmdId: spec.id,
      summary: spec.fields.length
        ? spec.fields.map((f) => `${f.label}=${currentValues[f.label]}`).join(', ')
        : 'empty payload',
      rawHex: formatHex(encoded.rawBytes),
      wireHex: formatHex(encoded.wireBytes),
      length: encoded.rawBytes.length,
    };

    const replyEncoded = encodePacketFrame(reply.cmdId, [{ type: 'utf', value: reply.summary }], keyText, encryptWire);
    const inEntry: TrafficEntry = {
      id: Date.now() + 1,
      time: stamp,
      direction: 'S → C',
      cmdName: reply.cmdName,
      cmdId: reply.cmdId,
      summary: reply.summary,
      rawHex: formatHex(replyEncoded.rawBytes),
      wireHex: formatHex(replyEncoded.wireBytes),
      length: replyEncoded.rawBytes.length,
    };

    setTraffic((prev) => [inEntry, outEntry, ...prev].slice(0, 24));
  };

  return (
    <div className="flex-1 overflow-y-auto bg-white dark:bg-slate-950 p-6 space-y-6">
      <div className="flex flex-wrap items-end justify-between gap-4 pb-4 border-b border-slate-200 dark:border-slate-800">
        <div>
          <h2 className="text-lg font-display font-semibold text-slate-900 dark:text-white">
            Binary Protocol Inspector
          </h2>
          <p className="mt-0.5 text-xs text-slate-500 dark:text-slate-400">
            Interactive packet encoder matching <span className="font-mono">src/network/Session.java</span> and <span className="font-mono">src/consts/Cmd.java</span>
          </p>
        </div>
        <div className="flex items-center gap-3">
          <label className="flex items-center gap-2 text-xs text-slate-600 dark:text-slate-300">
            <span>Session Key</span>
            <input
              type="text"
              value={keyText}
              onChange={(e) => setKeyText(e.target.value)}
              className="w-36 rounded-md border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-900 px-2.5 py-1 font-mono text-xs text-slate-900 dark:text-slate-100 focus:outline-none focus:ring-2 focus:ring-amber-500/50"
            />
          </label>
          <button
            type="button"
            onClick={() => setEncryptWire((v) => !v)}
            className="inline-flex items-center gap-1.5 px-3 py-1.5 text-xs font-medium rounded-md border border-slate-300 dark:border-slate-700 text-slate-700 dark:text-slate-200 hover:bg-slate-100 dark:hover:bg-slate-800 whitespace-nowrap shrink-0"
          >
            {encryptWire ? <Lock className="h-3.5 w-3.5 text-amber-500" /> : <Unlock className="h-3.5 w-3.5" />}
            <span>{encryptWire ? 'XOR Encrypted' : 'Plaintext'}</span>
          </button>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        <div className="lg:col-span-4 space-y-1 border border-slate-200 dark:border-slate-800 rounded-md p-2 bg-slate-50/60 dark:bg-slate-900/40">
          {COMMAND_SPECS.map((item) => {
            const active = item.id === selectedCmdId;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => setSelectedCmdId(item.id)}
                className={`w-full text-left px-3 py-2.5 rounded-md transition-colors ${
                  active
                    ? 'bg-amber-500/15 text-slate-950 dark:text-white'
                    : 'text-slate-700 dark:text-slate-300 hover:bg-slate-200/70 dark:hover:bg-slate-800/60'
                }`}
              >
                <div className="flex items-center justify-between gap-2 text-xs font-mono">
                  <span className="font-semibold">{item.name}</span>
                  <span className="text-slate-500 dark:text-slate-400 tabular-nums">{item.id}</span>
                </div>
                <div className="mt-0.5 text-[11px] text-slate-500 dark:text-slate-400 line-clamp-1">
                  {item.summary}
                </div>
              </button>
            );
          })}
        </div>

        <div className="lg:col-span-8 space-y-5">
          <div className="border border-slate-200 dark:border-slate-800 rounded-md p-5 space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <div>
                <h3 className="text-sm font-mono font-semibold text-slate-900 dark:text-white">
                  {spec.name} ({spec.id})
                </h3>
                <p className="text-xs text-slate-500 dark:text-slate-400 mt-0.5">
                  {spec.direction} · {spec.summary}
                </p>
              </div>
              <button
                type="button"
                onClick={handleSendSimulated}
                className="inline-flex items-center gap-1.5 px-3.5 py-2 text-xs font-medium rounded-md bg-amber-600 hover:bg-amber-500 text-white whitespace-nowrap shrink-0"
              >
                <Play className="h-3.5 w-3.5" />
                <span>Send Packet</span>
              </button>
            </div>

            {spec.fields.length > 0 ? (
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 pt-1">
                {spec.fields.map((field) => {
                  const key = `${spec.id}:${field.label}`;
                  return (
                    <label key={key} className="block space-y-1">
                      <span className="text-xs text-slate-600 dark:text-slate-300 font-mono">
                        {field.label} <span className="text-slate-400">({field.type})</span>
                      </span>
                      <input
                        type="text"
                        value={fieldValues[key] ?? ''}
                        onChange={(e) => setFieldValues((prev) => ({ ...prev, [key]: e.target.value }))}
                        className="w-full rounded-md border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-950 px-3 py-1.5 font-mono text-xs text-slate-900 dark:text-slate-100 focus:outline-none focus:ring-2 focus:ring-amber-500/50"
                      />
                    </label>
                  );
                })}
              </div>
            ) : (
              <p className="text-xs text-slate-500 dark:text-slate-400">
                This frame carries a zero-length payload.
              </p>
            )}

            <div className="grid grid-cols-1 gap-3 pt-2 border-t border-slate-200 dark:border-slate-800">
              <div>
                <div className="text-[11px] font-medium text-slate-500 dark:text-slate-400 mb-1 tabular-nums">
                  Plaintext frame ({encoded.rawBytes.length} bytes · header 3B + payload {encoded.payloadLen}B)
                </div>
                <div className="font-mono text-xs break-all p-3 rounded-md bg-slate-100 dark:bg-slate-900 text-slate-800 dark:text-slate-200">
                  {formatHex(encoded.rawBytes)}
                </div>
              </div>
              <div>
                <div className="text-[11px] font-medium text-slate-500 dark:text-slate-400 mb-1">
                  {encryptWire ? 'XOR wire bytes (sent over TCP socket)' : 'Wire bytes (unencrypted)'}
                </div>
                <div className="font-mono text-xs break-all p-3 rounded-md bg-slate-100 dark:bg-slate-900 text-amber-700 dark:text-amber-300">
                  {formatHex(encoded.wireBytes)}
                </div>
              </div>
            </div>
          </div>

          <div className="border border-slate-200 dark:border-slate-800 rounded-md overflow-hidden">
            <div className="flex items-center justify-between px-4 py-2.5 border-b border-slate-200 dark:border-slate-800 bg-slate-50/70 dark:bg-slate-900/40">
              <span className="text-xs font-semibold text-slate-700 dark:text-slate-200">
                Packet Trace Log
              </span>
              {traffic.length > 0 && (
                <button
                  type="button"
                  onClick={() => setTraffic([])}
                  className="inline-flex items-center gap-1 text-xs text-slate-500 hover:text-slate-900 dark:hover:text-white"
                >
                  <Trash2 className="h-3 w-3" />
                  <span>Clear</span>
                </button>
              )}
            </div>
            {traffic.length === 0 ? (
              <div className="p-6 text-center text-xs text-slate-500 dark:text-slate-400">
                Click Send Packet to encode a frame and observe the simulated server response.
              </div>
            ) : (
              <div className="divide-y divide-slate-200 dark:divide-slate-800 max-h-72 overflow-y-auto">
                {traffic.map((entry) => (
                  <div key={entry.id} className="px-4 py-2.5 text-xs space-y-1">
                    <div className="flex flex-wrap items-center justify-between gap-2">
                      <div className="flex items-center gap-2 font-mono">
                        <span className="text-slate-400 tabular-nums">{entry.time}</span>
                        <span className={entry.direction === 'C → S' ? 'text-sky-700 dark:text-sky-400 font-medium' : 'text-emerald-700 dark:text-emerald-400 font-medium'}>
                          {entry.direction}
                        </span>
                        <span className="text-slate-900 dark:text-white font-semibold">{entry.cmdName}</span>
                        <span className="text-slate-400 tabular-nums">({entry.cmdId})</span>
                      </div>
                      <span className="font-mono text-[11px] text-slate-400 tabular-nums">{entry.length} B</span>
                    </div>
                    <div className="text-slate-600 dark:text-slate-300">{entry.summary}</div>
                    <div className="font-mono text-[11px] text-slate-400 truncate">{entry.wireHex}</div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
