import express from 'express';
import cors from 'cors';
import childRoutes from './routes/childRoutes.js';
import transactionRoutes from './routes/transactionRoutes.js';
import boxRoutes from './routes/boxRoutes.js';
import parentRoutes from './routes/parentRoutes.js';
import petRoutes from './routes/petRoutes.js';
import adviceRoutes from './routes/adviceRoutes.js';

const app = express();

app.use(cors());
app.use(express.json());

app.get('/', (req, res) => {
  res.json({ message: 'Kid Finance Backend is running' });
});

app.use('/api/children', childRoutes);
app.use('/api/children', petRoutes);
app.use('/api/children', adviceRoutes);
app.use('/api/transactions', transactionRoutes);
app.use('/api/boxes', boxRoutes);
app.use('/api/parents', parentRoutes);

export default app;