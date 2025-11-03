const express = require("express");
const { createProxyMiddleware } = require("http-proxy-middleware");
const jwt = require("jsonwebtoken");
require("dotenv").config();

const app = express();
const PORT = 3000;
const decodedSecret = Buffer.from(process.env.SECRET_KEY, "base64");
/* ------------------- Middleware xác thực JWT ------------------- */
function authMiddleware(req, res, next) {
  const authHeader = req.headers["authorization"];
  if (!authHeader)
    return res.status(401).json({ error: "Missing Authorization header" });

  const token = authHeader.split(" ")[1]; // tách phần "Bearer "
  if (!token) return res.status(401).json({ error: "Missing token" });

  try {
    const decoded = jwt.verify(token, decodedSecret);
    console.log(decoded);

    next();
  } catch (err) {
    console.log(err);

    return res.status(403).json({ error: "Invalid or expired token" });
  }
}

/* ------------------- USER SERVICE ------------------- */
// Public routes
app.use(
  "/users/public",
  createProxyMiddleware({
    target: process.env.USER_SERVICE_URL,
    changeOrigin: true,
    pathRewrite: (path, req) => `/users/public${path}`, // giữ nguyên prefix
  })
);

// Private routes
app.use(
  "/users/private",
  authMiddleware,
  createProxyMiddleware({
    target: process.env.USER_SERVICE_URL,
    changeOrigin: true,
    pathRewrite: (path, req) => `/users/private${path}`,
  })
);

/* ------------------- ROOMVOICE SERVICE ------------------- */
app.use(
  "/roomvoice/private",
  authMiddleware,
  createProxyMiddleware({
    target: process.env.ROOM_SERVICE_URL,
    changeOrigin: true,
    pathRewrite: (path, req) => `/roomvoice/private${path}`,
  })
);

/* ------------------- CHAT SERVICE ------------------- */
app.use(
  "/chat",
  createProxyMiddleware({
    target: process.env.CHAT_SERVICE_URL,
    changeOrigin: true,
    pathRewrite: (path, req) => `/chat/public${path}`,
  })
);

/* ------------------- FILE SERVICE ------------------- */
app.use(
  "/files/public",
  createProxyMiddleware({
    target: process.env.FILE_SERVICE_URL,
    changeOrigin: true,
    pathRewrite: (path, req) => `/files/public${path}`,
  })
);

/* ------------------- Health check ------------------- */
app.get("/", (req, res) => {
  res.send("🌐 API Gateway is running 🚀");
});

/* ------------------- Start server ------------------- */
app.listen(PORT, () => {
  console.log(`✅ API Gateway listening on port ${PORT}`);
});
