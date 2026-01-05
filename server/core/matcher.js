import { store } from './store.js';
import config from '../config.js';

export function matchSMS(amount, provider) {
  const pendingTransactions = store.findByAmountAndStatus(
    parseInt(amount),
    'pending',
    provider
  );

  if (pendingTransactions.length === 0) {
    return null;
  }

  // Prendre la transaction la plus récente
  const transaction = pendingTransactions[0];
  
  // Vérifier la fenêtre de temps
  const createdAt = new Date(transaction.createdAt);
  const now = new Date();
  const diffMinutes = (now - createdAt) / (1000 * 60);

  if (diffMinutes > config.matchWindowMinutes) {
    return null; // Transaction trop ancienne
  }

  // Match trouvé : mettre à jour le statut
  store.updateStatus(transaction.id, 'success');
  
  return transaction.id;
}

