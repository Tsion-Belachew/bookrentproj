export interface Book {
  id?: number | null;
  title: string;
  author: string;
  isbn: string;
  category: string;
  edition: string;
  yearPublished: number;
  status: string;
  price: number;
  
  // Stock fields
  stock: number;      // Total copies (available + issued)
  issued: number;     // Books currently borrowed
  available: number;  // Books on hand (stock - issued)
  
  // Approval workflow fields
  approvalStatus?: string;   // PENDING, APPROVED, REJECTED
  actionType?: string;       // CREATE, UPDATE, DELETE
  submittedBy?: string;
  submittedAt?: string;
  approvedBy?: string;
  approvedAt?: string;
  rejectionReason?: string;
  isDeleted?: boolean;
  sourceType?: string;
}

export interface StockMovement {
  actionType: string;   // ADD or REMOVE
  sourceType: string;   // PURCHASE, GIFT, DONATION, LOST, THEFT, DAMAGED
  stock: number;        // Changed from quantity to stock
}

export interface BookRequest {
  title: string;
  author: string;
  isbn: string;
  category: string;
  edition: string;
  yearPublished: number;
  price: number;
  stock: number;        // Changed from quantity to stock
  sourceType?: string;
  actionType?: string;  // CREATE, UPDATE, DELETE
  deletionReason?: string;
}