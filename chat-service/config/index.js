import dotenv from 'dotenv';
dotenv.config();

const isProduction = process.env.NODE_ENV === 'production';

const config = isProduction 
  ? await import('./production.js') 
  : await import('./development.js');

export const { serverDomain, tcpPort, httpPort, allowedOrigins } = config;