// ================= BOOK INTERFACE =================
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
  stock: number;
  issued: number;
  available: number;
  
  // Approval workflow fields
  approvalStatus?: string;
  actionType?: string;
  submittedBy?: string;
  submittedAt?: string | null;  // ✅ Allow null
  approvedBy?: string | null;   // ✅ Allow null
  approvedAt?: string | null;   // ✅ Allow null
  rejectionReason?: string | null;  // ✅ Allow null
  isDeleted?: boolean;
  sourceType?: string;
}

// ================= STOCK MOVEMENT INTERFACE =================
export interface StockMovement {
  actionType: string;   // ADD or REMOVE
  sourceType: string;   // PURCHASE, GIFT, DONATION, LOST, THEFT, DAMAGED, BORROW, RETURN
  stock: number;        // Number of copies added or removed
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
  stock: number;        // Initial stock
  sourceType?: string;
  actionType?: string;  // CREATE, UPDATE, DELETE
  deletionReason?: string;
}

// ================= STOCK TRANSACTION INTERFACE =================
export interface StockTransaction {
  id?: number;
  bookId: number;
  action: 'ADD' | 'REMOVE';
  actionType: string;   // PURCHASE, GIFT, DONATION, LOST, THEFT, DAMAGED, BORROW, RETURN
  stock: number;        // How many copies were added or removed
  previousStock: number;
  newStock: number;
  performedBy: string;
  performedAt: string;
  notes?: string;
}