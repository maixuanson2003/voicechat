# Giai đoạn 1: Build
FROM node:20-alpine AS builder

WORKDIR /chatservice

COPY package*.json ./
RUN npm install --production=false

COPY . .
RUN npm run build

# Giai đoạn 2: Run
FROM node:20-alpine

WORKDIR /chatservice

COPY --from=builder /chatservice/package*.json ./
RUN npm install --omit=dev

COPY --from=builder /chatservice/dist ./dist

EXPOSE 4004

CMD ["node", "dist/src/main.js"]
