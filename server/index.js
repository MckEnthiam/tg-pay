import express from 'express';
import payRoutes from './routes/pay.js';
import { fileURLToPath } from 'url';
import { dirname, join } from 'path';
import { mkdirSync } from 'fs';

const __filename = fileURLToPath(import.meta.url);
const __dirname = dirname(__filename);

// Créer le dossier data si nécessaire
try {
  mkdirSync(join(__dirname, '../data'), { recursive: true });
} catch (e) {
  // Le dossier existe déjà
}

const app = express();

// Middleware
app.use(express.json());
app.use(express.urlencoded({ extended: true }));

// Routes
app.use('/', payRoutes);

// Route pour afficher success.html
app.get('/success', (req, res) => {
  res.sendFile(join(__dirname, 'views/success.html'));
});

// Route pour afficher pending.html
app.get('/pending', (req, res) => {
  res.sendFile(join(__dirname, 'views/pending.html'));
});

const PORT = process.env.PORT || 3000;

app.listen(PORT, () => {
  console.log(`Serveur TG-PAY démarré sur http://localhost:${PORT}`);
  console.log(`Test: http://localhost:${PORT}/pay/moov?amount=2000`);
});

