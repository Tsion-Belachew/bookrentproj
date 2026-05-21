export interface Book {
  id?: number | null;              // optional for new book creation
  title: string;            // book title
  author: string;           // author name
  isbn: string;            // ISBN number (unique identifier)
  category: string;        // e.g. Programming, Fiction, etc.
  edition: number | string;         // edition number (1, 2, 3...)
  yearPublished:  number | null;   // publication year
  quantity: number;        // number of copies available
  status?: string;         // AVAILABLE / BORROWED (optional, backend can set it)
  createdAt?: Date;       // optional (if backend supports timestamps)
  updatedAt?: Date;      // optional (if backend supports timestamps)
}