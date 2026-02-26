'use client';
import Link from "next/link";
import { useAuth } from "@/context/AuthContext";

export default function LandingPage() {
  const { user, logout } = useAuth();

  return (
    <div className="flex flex-col items-center justify-center min-h-screen bg-gray-100">
      <nav className="mb-8 p-4 bg-white shadow-sm w-full flex justify-center">
        <ul className="flex space-x-6 text-blue-600 font-bold items-center">
          {user ? (
            <>
              <li><button onClick={logout} className="text-red-500">Logout</button></li>
            </>
          ) : (
            <>
              <li><Link href="/login">Login</Link></li>
              <li><Link href="/register">Register</Link></li>
            </>
          )}
        </ul>
      </nav>
    </div>
  );
}