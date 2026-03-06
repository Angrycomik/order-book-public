const API_AUTH_URL = `${process.env.NEXT_PUBLIC_API_URL}/api/auth`;

export const authApi = {
  register: async (username, password) => {
    const res = await fetch(`${API_AUTH_URL}/register`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ username, password }),
      credentials: "include",
    });
    if (!res.ok) throw new Error("Registration failed");
    return res;
  },

  login: async (username, password) => {
    const res = await fetch(`${API_AUTH_URL}/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ username, password }),
      credentials: "include",
    });
    if (!res.ok) throw new Error("Invalid credentials");
    return res.json();
  },

  me: async () => {
    const res = await fetch(`${API_AUTH_URL}/me`, { credentials: "include" });
    if (!res.ok) throw new Error("Not authenticated");
    return res.json();
  },

  logout: async () => {
    return fetch(`${API_AUTH_URL}/logout`, {
      method: "POST",
      credentials: "include",
    });
  },
};
