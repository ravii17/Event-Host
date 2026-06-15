const express = require('express');
const router = express.Router();
const bcrypt = require('bcrypt');
const { v4: uuidv4 } = require('uuid');
const pool = require('../db');

// Module-level map to temporarily store registration OTP verification info
const tempRegistrationMap = new Map();

// POST /auth/buyer/register/send-otp
router.post('/register/send-otp', async (req, res) => {
  try {
    const { email, password } = req.body;
    if (!email || !password) {
      return res.status(400).json({ error: "Email and password are required" });
    }

    // Check users table - if email already exists, return 409
    const checkResult = await pool.query('SELECT user_id FROM users WHERE email = $1', [email]);
    if (checkResult.rows.length > 0) {
      return res.status(409).json({ error: "Email already registered" });
    }

    // Hash password with bcrypt
    const password_hash = await bcrypt.hash(password, 10);

    // Generate OTP = "123456"
    const otp = "123456";

    // Store in temp Map
    tempRegistrationMap.set(email, { email, password_hash, otp });

    return res.status(200).json({ success: true, otp });
  } catch (error) {
    console.error("Error in /register/send-otp:", error);
    return res.status(500).json({ error: "Internal server error" });
  }
});

// POST /auth/buyer/register/verify-otp
router.post('/register/verify-otp', async (req, res) => {
  try {
    const { email, otp } = req.body;
    if (!email || !otp) {
      return res.status(400).json({ error: "Email and otp are required" });
    }

    const entry = tempRegistrationMap.get(email);
    if (!entry) {
      return res.status(401).json({ error: "OTP expired" });
    }

    if (otp !== "123456") {
      return res.status(401).json({ error: "Invalid OTP" });
    }

    // Insert into users table
    const insertQuery = `
      INSERT INTO users (email, password_hash, role, kyc_status)
      VALUES ($1, $2, 'buyer', 'pending')
      RETURNING user_id, email, role, kyc_status
    `;
    const insertResult = await pool.query(insertQuery, [entry.email, entry.password_hash]);
    const user = insertResult.rows[0];

    // Delete temp Map entry
    tempRegistrationMap.delete(email);

    // Generate session token with uuid
    const token = uuidv4();

    return res.status(200).json({
      token,
      user_id: user.user_id,
      email: user.email,
      role: user.role,
      kyc_status: user.kyc_status
    });
  } catch (error) {
    console.error("Error in /register/verify-otp:", error);
    return res.status(500).json({ error: "Internal server error" });
  }
});

// POST /auth/buyer/login
router.post('/login', async (req, res) => {
  try {
    const { email, password } = req.body;
    if (!email || !password) {
      return res.status(400).json({ error: "Email and password are required" });
    }

    // Query users where email = $1 and role = 'buyer'
    const queryResult = await pool.query(
      'SELECT user_id, email, password_hash, role, kyc_status FROM users WHERE email = $1 AND role = $2',
      [email, 'buyer']
    );

    if (queryResult.rows.length === 0) {
      return res.status(403).json({ error: "Invalid credentials" });
    }

    const user = queryResult.rows[0];

    // Compare bcrypt passwords
    const match = await bcrypt.compare(password, user.password_hash);
    if (!match) {
      return res.status(401).json({ error: "Invalid credentials" });
    }

    // Generate session token with uuid
    const token = uuidv4();

    return res.status(200).json({
      token,
      user_id: user.user_id,
      email: user.email,
      role: user.role,
      kyc_status: user.kyc_status
    });
  } catch (error) {
    console.error("Error in /login:", error);
    return res.status(500).json({ error: "Internal server error" });
  }
});

// POST /auth/buyer/google
router.post('/google', async (req, res) => {
  try {
    const { email, name } = req.body;
    if (!email) {
      return res.status(400).json({ error: "Email is required" });
    }

    // Query users table by email
    const queryResult = await pool.query(
      'SELECT user_id, email, role, kyc_status FROM users WHERE email = $1',
      [email]
    );

    if (queryResult.rows.length > 0) {
      const user = queryResult.rows[0];

      if (user.role !== 'buyer') {
        return res.status(403).json({ error: "Email registered under a different role" });
      }

      // Generate session token with uuid
      const token = uuidv4();

      return res.status(200).json({
        token,
        user_id: user.user_id,
        email: user.email,
        role: user.role,
        kyc_status: user.kyc_status
      });
    } else {
      // Insert new user
      const insertQuery = `
        INSERT INTO users (email, name, role, kyc_status)
        VALUES ($1, $2, 'buyer', 'pending')
        RETURNING user_id, email, role, kyc_status
      `;
      const insertResult = await pool.query(insertQuery, [email, name || null]);
      const newUser = insertResult.rows[0];

      // Generate session token with uuid
      const token = uuidv4();

      return res.status(200).json({
        token,
        user_id: newUser.user_id,
        email: newUser.email,
        role: newUser.role,
        kyc_status: newUser.kyc_status
      });
    }
  } catch (error) {
    console.error("Error in /google:", error);
    return res.status(500).json({ error: "Internal server error" });
  }
});

module.exports = router;
