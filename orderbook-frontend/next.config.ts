import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  async rewrites() {
    const url = process.env.AWS_IP;
    if (!url) {
      throw new Error("missing AWS_IP environment variable");
    }
    return [
      {
        source: "/api/:path*",
        destination: `${url}/api/:path*`,
      },
      {
        source: "/ws-orderbook/:path*",
        destination: `${url}/ws-orderbook/:path*`,
      },
    ];
  },
};

export default nextConfig;
