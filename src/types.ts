export interface TreeNode {
  name: string;
  path: string;
  type: 'dir' | 'file';
  size?: number;
  lines?: number;
  children?: TreeNode[];
}

export interface ProjectStats {
  files: number;
  lines: number;
  bytes: number;
}

export interface FilePayload {
  path: string;
  content: string;
  size: number;
  lines: number;
  updatedAt: string;
  language: string;
}

export interface SearchHit {
  path: string;
  line: number;
  text: string;
}

export interface SqlColumn {
  name: string;
  definition: string;
  nullable: boolean;
  isPrimary: boolean;
}

export interface SqlTable {
  name: string;
  columns: SqlColumn[];
  indexes: string[];
  foreignKeys: string[];
  seedRows: number;
  startLine: number;
  sql: string;
}

export interface SchemaResponse {
  database: string;
  engine: string;
  tables: SqlTable[];
  rawSize: number;
  rawLines: number;
}

export type ActiveTab = 'source' | 'database' | 'protocol' | 'guide';
