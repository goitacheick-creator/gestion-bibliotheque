/**
 * Informations envoyées au backend pour se connecter.
 */
export interface LoginRequest {
  username: string;
  password: string;
}

/**
 * Réponse renvoyée par Spring Boot après une connexion réussie.
 */
export interface AuthResponse {
  token: string;
  tokenType: string;
  expiresIn: number;
  username: string;
  role: string;
}
