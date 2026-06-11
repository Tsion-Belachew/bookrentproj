export interface User {
  id?: number;
  userName: string;
  email: string;
  password: string;
  authority?: string;
  status?: string;
}