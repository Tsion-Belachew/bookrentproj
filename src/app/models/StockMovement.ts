export interface StockMovement {
  actionType: string;   // ADD or REMOVE
  sourceType: string;   // PURCHASE, GIFT, DONATION, LOST, THEFT, DAMAGED, BORROW, RETURN
  stock: number;        // Changed from quantity to stock - number of copies added or removed
}