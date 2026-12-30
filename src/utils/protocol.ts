export const SESSION_KEY = 'HENDY_NRO_KEY';

export interface CommandSpec {
  id: number;
  name: string;
  direction: 'C → S' | 'S → C' | 'Both';
  summary: string;
  fields: { label: string; type: 'byte' | 'short' | 'int' | 'utf'; defaultValue: string }[];
}

export const COMMAND_SPECS: CommandSpec[] = [
  {
    id: -27,
    name: 'GET_SESSION_ID',
    direction: 'Both',
    summary: 'Initiates session handshake and delivers XOR key bytes.',
    fields: [],
  },
  {
    id: 0,
    name: 'LOGIN',
    direction: 'C → S',
    summary: 'Authenticates player account against Hendy.sql account table.',
    fields: [
      { label: 'username', type: 'utf', defaultValue: 'tester01' },
      { label: 'password', type: 'utf', defaultValue: 'demo1234' },
    ],
  },
  {
    id: -7,
    name: 'PLAYER_MOVE',
    direction: 'Both',
    summary: 'Updates player coordinates inside the active Zone.',
    fields: [
      { label: 'x', type: 'short', defaultValue: '420' },
      { label: 'y', type: 'short', defaultValue: '360' },
    ],
  },
  {
    id: -45,
    name: 'PLAYER_ATTACK_MOB',
    direction: 'C → S',
    summary: 'Requests skill strike against a mob instance ID.',
    fields: [{ label: 'mobInstanceId', type: 'byte', defaultValue: '0' }],
  },
  {
    id: -20,
    name: 'ITEM_PICKUP',
    direction: 'C → S',
    summary: 'Claims a ground item drop inside the player zone.',
    fields: [{ label: 'dropId', type: 'int', defaultValue: '1' }],
  },
  {
    id: 32,
    name: 'NPC_MENU',
    direction: 'Both',
    summary: 'Opens village elder or shopkeeper dialog (0=Ông Gôhan, 7=Bulma, 13=Quy Lão Kame).',
    fields: [{ label: 'npcTemplateId', type: 'short', defaultValue: '7' }],
  },
  {
    id: 44,
    name: 'CHAT_MAP',
    direction: 'Both',
    summary: 'Broadcasts a sanitized UTF-8 message to players in the zone.',
    fields: [{ label: 'text', type: 'utf', defaultValue: 'Ai train Đồi hoa cúc không?' }],
  },
];

function writeShort(target: number[], val: number) {
  const n = val & 0xffff;
  target.push((n >> 8) & 0xff, n & 0xff);
}

function writeInt(target: number[], val: number) {
  const n = val >>> 0;
  target.push((n >> 24) & 0xff, (n >> 16) & 0xff, (n >> 8) & 0xff, n & 0xff);
}

function writeUTF(target: number[], str: string) {
  const encoded = new TextEncoder().encode(str);
  writeShort(target, encoded.length);
  encoded.forEach((b) => target.push(b));
}

export function encodePacketFrame(
  cmd: number,
  fields: { type: 'byte' | 'short' | 'int' | 'utf'; value: string }[],
  keyString = SESSION_KEY,
  encrypted = true
): { rawBytes: number[]; wireBytes: number[]; payloadLen: number } {
  const payload: number[] = [];
  for (const field of fields) {
    if (field.type === 'byte') {
      payload.push((Number(field.value) || 0) & 0xff);
    } else if (field.type === 'short') {
      writeShort(payload, Number(field.value) || 0);
    } else if (field.type === 'int') {
      writeInt(payload, Number(field.value) || 0);
    } else {
      writeUTF(payload, field.value);
    }
  }

  const rawBytes: number[] = [cmd & 0xff, (payload.length >> 8) & 0xff, payload.length & 0xff, ...payload];
  if (!encrypted || keyString.length === 0) {
    return { rawBytes, wireBytes: [...rawBytes], payloadLen: payload.length };
  }

  const key = Array.from(new TextEncoder().encode(keyString));
  let curW = 0;
  const wireBytes = rawBytes.map((b) => {
    const out = (key[curW] ^ b) & 0xff;
    curW = (curW + 1) % key.length;
    return out;
  });
  return { rawBytes, wireBytes, payloadLen: payload.length };
}

export function formatHex(bytes: number[]): string {
  return bytes.map((b) => b.toString(16).toUpperCase().padStart(2, '0')).join(' ');
}
