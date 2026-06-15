const express = require('express');
const dotenv = require('dotenv');
const buyerAuthRouter = require('./routes/buyerAuth');

dotenv.config();

const app = express();
app.use(express.json());

// GET /health -> 200 { status: "ok" }
app.get('/health', (req, res) => {
  return res.status(200).json({ status: "ok" });
});

// Mount routes under /auth/buyer
app.use('/auth/buyer', buyerAuthRouter);

// 404 handler returning JSON
app.use((req, res) => {
  return res.status(404).json({ error: "Not Found" });
});

const PORT = process.env.PORT || 3001;
app.listen(PORT, () => {
  console.log(`Server is running on port ${PORT}`);
});
