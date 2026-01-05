import Database from 'better-sqlite3';
import { fileURLToPath } from 'url';
import { dirname, join } from 'path';

const __filename = fileURLToPath(import.meta.url);
const __dirname = dirname(__filename);

const db = new Database(join(__dirname, '../../data/transactions.db'));

// Créer la table si elle n'existe pas
db.exec(`
  CREATE TABLE IF NOT EXISTS transactions (
    id TEXT PRIMARY KEY,
    provider TEXT NOT NULL,
    amount INTEGER NOT NULL,
    status TEXT NOT NULL DEFAULT 'pending',
    createdAt TEXT NOT NULL,
    matchedAt TEXT
  )
`);

export const store = {
  create(transaction) {
    const stmt = db.prepare(`
      INSERT INTO transactions (id, provider, amount, status, createdAt)
      VALUES (?, ?, ?, ?, ?)
    `);
    stmt.run(
      transaction.id,
      transaction.provider,
      transaction.amount,
      transaction.status,
      transaction.createdAt
    );
  },

  findById(id) {
    const stmt = db.prepare('SELECT * FROM transactions WHERE id = ?');
    return stmt.get(id);
  },

  findByAmountAndStatus(amount, status, provider) {
    const stmt = db.prepare(`
      SELECT * FROM transactions 
      WHERE amount = ? AND status = ? AND provider = ?
      ORDER BY createdAt DESC
    `);
    return stmt.all(amount, status, provider);
  },

  updateStatus(id, status) {
    const stmt = db.prepare(`
      UPDATE transactions 
      SET status = ?, matchedAt = ?
      WHERE id = ?
    `);
    stmt.run(status, new Date().toISOString(), id);
  }
};

