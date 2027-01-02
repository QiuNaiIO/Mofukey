FROM node:20-alpine

WORKDIR /app

ENV PORT=3000
ENV DATA_FILE=/app/data.json

COPY package.json ./
COPY server.js payments.js data.json ./
COPY public ./public

EXPOSE 3000

CMD ["node", "server.js"]
