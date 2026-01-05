import { randomBytes } from 'crypto';

export function createPaymentIntent(provider, amount) {
  const id = `tx_${randomBytes(12).toString('hex')}`;
  const createdAt = new Date().toISOString();
  
  return {
    id,
    provider,
    amount: parseInt(amount),
    createdAt,
    status: 'pending'
  };
}

