import config from '../config.js';

export function generateUSSDCode(provider, amount, receiverPhone) {
  const operator = config.operators[provider];
  if (!operator) {
    throw new Error(`Provider ${provider} not supported`);
  }

  const template = operator.ussdTemplate;
  return template
    .replace('{receiver}', receiverPhone)
    .replace('{amount}', amount);
}

