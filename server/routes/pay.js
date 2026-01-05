import express from 'express';
import { createPaymentIntent } from '../core/intent.js';
import { generateUSSDCode } from '../core/ussd.js';
import { matchSMS } from '../core/matcher.js';
import { store } from '../core/store.js';
import config from '../config.js';
import { fileURLToPath } from 'url';
import { dirname, join } from 'path';
import { readFileSync } from 'fs';

const __filename = fileURLToPath(import.meta.url);
const __dirname = dirname(__filename);

const router = express.Router();

// Route GET /pay/:provider
router.get('/pay/:provider', (req, res) => {
  const { provider } = req.params;
  const { amount } = req.query;

  if (!amount || isNaN(amount)) {
    return res.status(400).send('Amount parameter is required and must be a number');
  }

  if (!config.operators[provider]) {
    return res.status(400).send(`Provider ${provider} not supported`);
  }

  // Créer l'intention de paiement
  const intent = createPaymentIntent(provider, amount);
  store.create(intent);

  // Générer le code USSD
  const ussdCode = generateUSSDCode(provider, amount, config.receiverPhone);

  // Lire et injecter les données dans le template
  try {
    let html = readFileSync(join(__dirname, '../views/pay.html'), 'utf-8');
    html = html
      .replace(/{{USSD_CODE}}/g, ussdCode)
      .replace(/{{AMOUNT}}/g, amount)
      .replace(/{{PROVIDER}}/g, provider.toUpperCase())
      .replace(/{{TX_ID}}/g, intent.id);
    
    res.send(html);
  } catch (err) {
    console.error('Error reading template:', err);
    res.status(500).send('Error loading payment page');
  }
});

// Route POST /sms (réception SMS parsé)
router.post('/sms', express.json(), (req, res) => {
  const { amount, from, timestamp, provider } = req.body;

  if (!amount || !provider) {
    return res.status(400).json({ error: 'amount and provider are required' });
  }

  const txId = matchSMS(amount, provider);

  if (txId) {
    res.json({ success: true, transactionId: txId });
  } else {
    res.json({ success: false, message: 'No matching transaction found' });
  }
});

// Route GET /status/:txId
router.get('/status/:txId', (req, res) => {
  const { txId } = req.params;
  const transaction = store.findById(txId);

  if (!transaction) {
    return res.status(404).json({ error: 'Transaction not found' });
  }

  res.json({
    id: transaction.id,
    provider: transaction.provider,
    amount: transaction.amount,
    status: transaction.status,
    createdAt: transaction.createdAt,
    matchedAt: transaction.matchedAt
  });
});

export default router;

