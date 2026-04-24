require("dotenv").config();

const http = require("http");
const mongoose = require("mongoose");

const { createApp } = require("./app");
const { configureSocket } = require("./services/socketService");

const PORT = Number(process.env.PORT || 4000);

async function startServer() {
  await mongoose.connect(process.env.MONGODB_URI);

  const app = createApp();
  const server = http.createServer(app);
  const io = configureSocket(server);

  app.set("io", io);

  server.listen(PORT, () => {
    console.log(`API listening on port ${PORT}`);
  });
}

startServer().catch((error) => {
  console.error("Failed to start server:", error);
  process.exit(1);
});

