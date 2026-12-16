import Database from 'better-sqlite3';
import fs from 'node:fs';
import path from 'node:path';
import dotenv from 'dotenv';
dotenv.config();
const file = process.env.DATABASE_PATH || './data/medo.sqlite';
fs.mkdirSync(path.dirname(path.resolve(file)), {recursive:true});
export const db = new Database(file);
db.pragma('journal_mode = WAL');
db.pragma('foreign_keys = ON');
db.exec(`
CREATE TABLE IF NOT EXISTS users(id TEXT PRIMARY KEY,email TEXT UNIQUE NOT NULL,password_hash TEXT NOT NULL,role TEXT NOT NULL DEFAULT 'user',status TEXT NOT NULL DEFAULT 'active',plan TEXT NOT NULL DEFAULT 'free',created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP);
CREATE TABLE IF NOT EXISTS servers(id TEXT PRIMARY KEY,name TEXT NOT NULL,country TEXT NOT NULL,city TEXT NOT NULL,host TEXT NOT NULL,openvpn_port INTEGER NOT NULL DEFAULT 1194,hub TEXT NOT NULL DEFAULT 'MEDO',enabled INTEGER NOT NULL DEFAULT 1,created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP);
CREATE TABLE IF NOT EXISTS vpn_credentials(user_id TEXT PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,vpn_username TEXT UNIQUE NOT NULL,vpn_password TEXT NOT NULL,created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP);
CREATE TABLE IF NOT EXISTS sessions(id TEXT PRIMARY KEY,user_id TEXT NOT NULL REFERENCES users(id),device TEXT,created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,last_seen TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP);
`);
