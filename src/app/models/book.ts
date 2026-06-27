export interface Book {
  id?: number | null;              // optional for new book creation
  title: string;                   // book title
  author: string;                  // author name
  isbn: string;                    // ISBN number (unique identifier)
  category: string;                // e.g. Programming, Fiction, etc.
  edition: string;                 // edition (1st, 2nd, 3rd...)
  yearPublished: number | null;    // publication year
  
  // ================= STOCK FIELDS =================
  stock: number;                   // Total copies (available + issued)
  issued: number;                  // Books currently borrowed
  available: number;               // Books on hand (stock - issued)
  
  price: number;                   // Book price
  status?: string;                 // AVAILABLE / NOT_AVAILABLE / DELETED
  
  // ================= APPROVAL WORKFLOW FIELDS =================
  approvalStatus?: string;         // PENDING / APPROVED / REJECTED
  actionType?: string;             // CREATE / UPDATE / DELETE
  submittedBy?: string;            // Who submitted the book
  submittedAt?: string;            // When submitted
  approvedBy?: string;             // Who approved the book
  approvedAt?: string;             // When approved
  rejectionReason?: string;        // Why rejected
  isDeleted?: boolean;             // Soft delete flag
  sourceType?: string;             // PURCHASE / GIFT / DONATION etc.
  
  createdAt?: Date;                // optional (if backend supports timestamps)
  updatedAt?: Date;                // optional (if backend supports timestamps)
}

// ================= STOCK TRANSACTION INTERFACE =================
export interface StockTransaction {
  id?: number;
  bookId: number;
  action: 'ADD' | 'REMOVE';        // ADD or REMOVE
  actionType: string;               // PURCHASE, GIFT, DONATION, LOST, THEFT, DAMAGED, BORROW, RETURN
  stock: number;                    // How many copies were added or removed
  previousStock: number;            // Previous stock before change
  newStock: number;                 // New stock after change
  performedBy: string;              // Who performed the action
  performedAt: string;              // When it happened
  notes?: string;                   // Optional notes
}

// ================= BOOK REQUEST INTERFACE =================
export interface BookRequest {
  title: string;
  author: string;
  isbn: string;
  category: string;
  edition: string;
  yearPublished: number;
  price: number;
  stock: number;                    // Changed from quantity to stock
  sourceType?: string;
  actionType?: string;              // CREATE, UPDATE, DELETE
  deletionReason?: string;
}

// ================= STOCK MOVEMENT INTERFACE =================
export interface StockMovement {
  actionType: string;               // ADD or REMOVE
  sourceType: string;               // PURCHASE, GIFT, DONATION, LOST, THEFT, DAMAGED
  stock: number;                    // Changed from quantity to stock
}