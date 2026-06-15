const { Pool } = require('pg');
require('dotenv').config();

const pool = new Pool({
  host: process.env.PG_HOST || 'localhost',
  port: parseInt(process.env.PG_PORT || '5433', 10),
  database: process.env.PG_DATABASE || 'Promotr',
  user: process.env.PG_USER || 'postgres',
  password: process.env.PG_PASSWORD || 'yourpassword',
});

module.exports = pool;
