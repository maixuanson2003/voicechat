const express = require("express");
const { createProxyMiddleware } = require("http-proxy-middleware");
const jwt = require("jsonwebtoken");

const app = express();
const PORT = 3000;

// Middleware xác thực JWT
function authMiddleware(req, res, next) {
  const token = req.headers["authorization"]?.split(" ")[1]; // "Bearer <token>"
  if (!token) return res.status(401).json({ error: "Token required" });

  jwt.verify(token, "mysecretkey", (err, decoded) => {
    if (err) return res.status(403).json({ error: "Invalid token" });
    req.user = decoded; // lưu thông tin user vào request
    next();
  });
}

// ===============================
// User service (public toàn bộ)
app.use(
  "/user/public",
  createProxyMiddleware({
    target: "http://localhost:4001",
    changeOrigin: true,
    pathRewrite: { "^/users": "" },
  })
);
app.use(
  "/user/private",
  authMiddleware,
  createProxyMiddleware({
    target: "http://localhost:4001",
    changeOrigin: true,
    pathRewrite: { "^/users": "" },
  })
);

// Order service (private toàn bộ)
app.use(
  "/chat",
  authMiddleware,
  createProxyMiddleware({
    target: "http://localhost:4002",
    changeOrigin: true,
    pathRewrite: { "^/orders": "" },
  })
);

// Product service
// 🟢 Public routes
app.use(
  "/products/public",
  createProxyMiddleware({
    target: "http://localhost:4003",
    changeOrigin: true,
    pathRewrite: { "^/products/public": "/public" },
  })
);

// 🔒 Private routes
app.use(
  "/products/private",
  authMiddleware,
  createProxyMiddleware({
    target: "http://localhost:4003",
    changeOrigin: true,
    pathRewrite: { "^/products/private": "/private" },
  })
);

// Health check
app.get("/", (req, res) => {
  res.send("API Gateway is running 🚀");
});

app.listen(PORT, () => {
  console.log(`API Gateway listening on port ${PORT}`);
});
