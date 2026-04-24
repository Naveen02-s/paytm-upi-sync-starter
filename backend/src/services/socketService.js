const { Server } = require("socket.io");
const jwt = require("jsonwebtoken");

function configureSocket(server) {
  const io = new Server(server, {
    cors: {
      origin: process.env.CLIENT_ORIGIN || "*",
      methods: ["GET", "POST"],
    },
  });

  io.use((socket, next) => {
    try {
      const token = socket.handshake.auth?.token;
      const payload = jwt.verify(token, process.env.JWT_SECRET);
      socket.userId = payload.sub;
      return next();
    } catch (_error) {
      return next(new Error("Unauthorized socket"));
    }
  });

  io.on("connection", (socket) => {
    socket.join(`user:${socket.userId}`);

    socket.on("disconnect", () => {
      socket.leave(`user:${socket.userId}`);
    });
  });

  return io;
}

function emitTransactionCreated(io, userId, transaction, summary) {
  io.to(`user:${userId}`).emit("transaction:new", transaction);
  io.to(`user:${userId}`).emit("summary:update", summary);
}

module.exports = {
  configureSocket,
  emitTransactionCreated,
};

