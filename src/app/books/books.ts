import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { BorrowService } from '../services/borrow.service';
import { BookService } from '../services/book.service';
import { Book, BookRequest, StockMovement } from '../interfaces/book.interface'; 

declare var bootstrap: any;

@Component({
  selector: 'app-books',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './books.html',
  styleUrls: ['./books.css']
})

export class BooksComponent implements OnInit {
 
  books: Book[] = [];   //  Main books table - shows ALL books
  pendingBooks: Book[] = []; //  Pending books table - only for Super Admin approval
  pendingDeleteBooks: Book[] = []; // Pending deletion requests
  pendingUpdateBooks: Book[] = []; // Pending update requests
  message: string = '';
  userAuthority: string = '';
  isAdmin: boolean = false;
  isSuperAdmin: boolean = false;
  username: string = '';
  
  // ================= SEARCH AND FILTER =================
  searchTerm: string = '';
  statusFilter: string = '';
  filteredBooks: Book[] = [];
  
  // ================= LAZY LOADING =================
  isLoading: boolean = false;
  currentPage: number = 0;
  pageSize: number = 1000;
  totalBooks: number = 0;
  hasMoreBooks: boolean = true;
  
  // Flag to track if an approved book is being edited by Admin
  bookWasApproved: boolean = false;
  
  private api = 'http://localhost:8080/api/books';
  private superApi = 'http://localhost:8080/api/super/books';
  
  // ================= BOOK MODEL =================
  book: Partial<Book> = {
    id: null,
    title: '',
    author: '',
    isbn: '',
    category: '',
    edition: '',
    yearPublished: new Date().getFullYear(),
    status: 'PENDING',
    price: 0,
    stock: 0,
    issued: 0,
    available: 0,
    approvalStatus: 'PENDING',
    submittedBy: '',
    submittedAt: null,
    approvedBy: null,
    approvedAt: null,
    rejectionReason: null
  };
  
  // ================= STOCK MODEL =================
  stockActionType: string = '';
  stockSourceType: string = '';
  stock: number = 0;
  
  addSources = ['PURCHASE', 'GIFT', 'DONATION', 'TRANSFER', 'OTHER_ADD'];
  removeSources = ['THEFT', 'LOST', 'DAMAGE', 'OTHER_REMOVE'];
  
  constructor(
    private http: HttpClient,
    private borrowService: BorrowService,
    private bookService: BookService,
  ) {}
  
  ngOnInit() {
    this.checkUserAuthority();
    this.loadBooks();
    if (this.isSuperAdmin) {
      this.loadPendingBooks();
      this.loadPendingDeletions();
      this.loadPendingUpdates();
    }
  }
  
  // ================= CHECK USER authority =================
  checkUserAuthority() {
    const user = JSON.parse(localStorage.getItem('user') || '{}');
    this.userAuthority = user.authority || 'USER';
    this.username = user.username || 'unknown';
    this.isAdmin = this.userAuthority === 'ADMIN';
    this.isSuperAdmin = this.userAuthority === 'SUPER_ADMIN';
    console.log('User authority:', this.userAuthority, 'Is Admin:', this.isAdmin, 'Is Super Admin:', this.isSuperAdmin);
  }
  
  // ================= LOAD BOOKS WITH LAZY LOADING =================
  loadBooks(reset: boolean = true) {
    if (this.isLoading) return;
    
    if (reset) {
      this.currentPage = 0;
      this.books = [];
      this.hasMoreBooks = true;
    }
    
    if (!this.hasMoreBooks) return;
    
    this.isLoading = true;
    
    let url = this.api;
    const params = `?page=${this.currentPage}&size=${this.pageSize}`;
    
    // Admin and Super Admin see ALL books
    if (this.isAdmin || this.isSuperAdmin) {
      url = `${this.api}/all${params}`;
    } else {
      url = `${this.api}/approved${params}`;
    }

    console.log('📡 FETCHING BOOKS FROM:', url);

    this.http.get<any>(url, { withCredentials: true }).subscribe({
      next: (response) => {
        console.log("📊 RAW JSON RESPONSE:", JSON.stringify(response, null, 2));   
        
        if (Array.isArray(response) && response.length > 0) {
          console.log("📊 FIRST ITEM KEYS:", Object.keys(response[0]));
          console.log("📊 FIRST ITEM:", response[0]);
        }

        let booksData: Book[] = [];
        let totalElements = 0;
        
        if (response.content) {
          booksData = response.content;
          totalElements = response.totalElements;
          this.totalBooks = totalElements;
          this.hasMoreBooks = !response.last;
        } else if (Array.isArray(response)) {
          booksData = response;
          this.hasMoreBooks = false;
        } else {
          booksData = response;
          this.hasMoreBooks = false;
        }
        
        console.log("📊 NUMBER OF BOOKS:", booksData.length);
        console.log("📊 TOTAL BOOKS:", totalElements);
        console.log("📊 HAS MORE:", this.hasMoreBooks);

        const transformedBooks = booksData.map(book => ({
          ...book,
          stock: book.stock || 0,
          available: book.available || 0,
          issued: book.issued || 0
        }));
        
        console.log("📊 FIRST 5 BOOKS WITH STOCK:");
        transformedBooks.slice(0, 5).forEach((book, index) => {
          console.log(`  ${index + 1}. ${book.title} - Stock: ${book.stock}, Issued: ${book.issued}, Available: ${book.available}`);
        });
        
        if (reset) {
          this.books = transformedBooks;
        } else {
          this.books = [...this.books, ...transformedBooks];
        }
        
        this.currentPage++;
        this.isLoading = false;
        
        this.filterBooks();
        
        console.log("📊 TOTAL BOOKS LOADED:", this.books.length);
        console.log("📊 PENDING:", this.getPendingCount());
        console.log("📊 APPROVED:", this.getApprovedCount());
        console.log("📊 REJECTED:", this.getRejectedCount());

        if (this.books.length > 0) {
          console.log("📊 FINAL BOOKS ARRAY - FIRST BOOK:", this.books[0]);
          console.log("📊 FINAL Stock:", this.books[0].stock);
          console.log("📊 FINAL Issued:", this.books[0].issued);
          console.log("📊 FINAL Available:", this.books[0].available);
        }
      },
      error: (err) => {
        console.error("LOAD BOOKS ERROR:", err);
        this.message = "Failed to load books!";
        this.isLoading = false;
      }
    });
  }

  // ================= LOAD MORE BOOKS (Infinite Scroll) =================
  loadMoreBooks() {
    if (!this.isLoading && this.hasMoreBooks) {
      this.loadBooks(false);
    }
  }
  
  // ================= LOAD PENDING BOOKS (Super Admin Only) =================
  loadPendingBooks() {
    if (!this.isSuperAdmin) {
      console.log('⚠️ Not Super Admin, skipping pending books load');
      return;
    }
    
    console.log('📤 Loading pending books from backend...');
    const url = `${this.superApi}/pending`;
    
    this.http.get<Book[]>(url, { withCredentials: true }).subscribe({
      next: (data) => {
        console.log("📊 PENDING BOOKS FROM BACKEND:", data);
        console.log("📊 NUMBER OF PENDING BOOKS:", data.length);
        
        this.pendingBooks = data.map(book => ({
          ...book,
          stock: book.stock || 0,
          available: book.available || 0,
          issued: book.issued || 0
        }));
        
        console.log("📊 TRANSFORMED PENDING BOOKS:", this.pendingBooks);
      },
      error: (err) => {
        console.error("❌ LOAD PENDING BOOKS ERROR:", err);
        if (err.status === 403) {
          this.message = "❌ Permission denied! Only Super Admin can view pending books.";
        }
      }
    });
  }

  // ================= LOAD PENDING DELETIONS (Super Admin Only) =================
  loadPendingDeletions() {
    if (!this.isSuperAdmin) return;
    
    console.log('📤 Loading pending deletions from backend...');
    const url = `${this.superApi}/pending-deletions`;
    
    this.http.get<Book[]>(url, { withCredentials: true }).subscribe({
      next: (data) => {
        console.log("📊 PENDING DELETIONS FROM BACKEND:", data);
        this.pendingDeleteBooks = data.map(book => ({
          ...book,
          stock: book.stock || 0,
          available: book.available || 0,
          issued: book.issued || 0
        }));
      },
      error: (err) => {
        console.error("❌ LOAD PENDING DELETIONS ERROR:", err);
      }
    });
  }

  // ================= LOAD PENDING UPDATES (Super Admin Only) =================
  loadPendingUpdates() {
    if (!this.isSuperAdmin) return;
    
    console.log('📤 Loading pending updates from backend...');
    const url = `${this.superApi}/pending-updates`;
    
    this.http.get<Book[]>(url, { withCredentials: true }).subscribe({
      next: (data) => {
        console.log("📊 PENDING UPDATES FROM BACKEND:", data);
        this.pendingUpdateBooks = data.map(book => ({
          ...book,
          stock: book.stock || 0,
          available: book.available || 0,
          issued: book.issued || 0
        }));
      },
      error: (err) => {
        console.error("❌ LOAD PENDING UPDATES ERROR:", err);
      }
    });
  }
  
  // ====== ADMIN ADDS BOOK - Goes to PENDING ======
  addBookForApproval() {
    if (!this.book.title || !this.book.author || !this.book.isbn) {
      this.message = "Please fill in Title, Author, and ISBN!";
      return;
    }

    if (this.book.yearPublished && (this.book.yearPublished < 1000 || this.book.yearPublished > new Date().getFullYear())) {
      this.message = "Please enter a valid year!";
      return;
    }

    const bookRequest: BookRequest = {
      title: this.book.title || '',
      author: this.book.author || '',
      isbn: this.book.isbn || '',
      category: this.book.category || 'FICTION',
      edition: this.book.edition || '1st',
      yearPublished: this.book.yearPublished || new Date().getFullYear(),
      price: this.book.price || 0,
      stock: this.stock || 1,
      sourceType: this.stockSourceType || 'PURCHASE',
      actionType: this.book.id ? 'UPDATE' : 'CREATE'
    };

    console.log('📤 PAYLOAD SENT FOR APPROVAL:', bookRequest);

    if (!this.isAdmin) {
      this.message = "Only Admin can add books!";
      return;
    }

    if (this.bookWasApproved && this.book.id) {
      this.http.put(`${this.api}/submit-update/${this.book.id}`, bookRequest, { withCredentials: true }).subscribe({
        next: () => {
          this.message = "📤 Book update submitted for Super Admin approval!";
          this.loadBooks(true);
          this.resetForm();
          this.closeModal();
          if (this.isSuperAdmin) {
            this.loadPendingBooks();
            this.loadPendingUpdates();
          }
        },
        error: (err) => {
          console.error("❌ SUBMIT UPDATE ERROR:", err);
          this.message = "Failed to submit book update for approval!";
        }
      });
    } else {
      this.http.post(`${this.api}/submit`, bookRequest, { withCredentials: true }).subscribe({
        next: () => {
          this.message = this.book.id ? "📤 Book update submitted for Super Admin approval!" 
                                     : "📤 Book submitted for Super Admin approval!";
          this.loadBooks(true);
          this.resetForm();
          this.closeModal();
          if (this.isSuperAdmin) {
            this.loadPendingBooks();
          }
        },
        error: (err) => {
          console.error("❌ SUBMIT ERROR:", err);
          this.message = "Failed to submit book for approval!";
        }
      });
    }
  }

  // ====== SUPER ADMIN SAVES BOOK DIRECTLY ======
  saveBookDirectly() {
    if (!this.isSuperAdmin) {
      this.message = "Only Super Admin can add books directly!";
      return;
    }

    const bookRequest: BookRequest = {
      title: this.book.title || '',
      author: this.book.author || '',
      isbn: this.book.isbn || '',
      category: this.book.category || 'FICTION',
      edition: this.book.edition || '1st',
      yearPublished: this.book.yearPublished || new Date().getFullYear(),
      price: this.book.price || 0,
      stock: this.stock || 1,
      sourceType: this.stockSourceType || 'PURCHASE',
      actionType: this.book.id ? 'UPDATE' : 'CREATE'
    };

    console.log('📤 PAYLOAD SENT (Direct Save by Super Admin):', bookRequest);

    if (this.book.id) {
      this.http.put(`${this.api}/${this.book.id}`, bookRequest, { withCredentials: true }).subscribe({
        next: () => {
          this.message = "✅ Book updated successfully!";
          this.loadBooks(true);
          this.resetForm();
          this.closeModal();
        },
        error: (err) => {
          console.error("❌ UPDATE ERROR:", err);
          this.message = "Failed to update book!";
        }
      });
    } else {
      this.http.post(this.api, bookRequest, { withCredentials: true }).subscribe({
        next: () => {
          this.message = "✅ Book added successfully!";
          this.loadBooks(true);
          this.resetForm();
          this.closeModal();
        },
        error: (err) => {
          console.error("❌ CREATE ERROR:", err);
          this.message = "Failed to add book!";
        }
      });
    }
  }

  // ====== SAVE BOOK (Smart - decides based on authority) ======
  saveBook() {
    if (this.isSuperAdmin) {
      this.saveBookDirectly();
    } else if (this.isAdmin) {
      this.addBookForApproval();
    } else {
      this.message = "You don't have permission to add books!";
    }
  }

  // ================= SUPER ADMIN APPROVES BOOK =================
  approveBook(bookId: number | null | undefined) {
    if (!bookId) {
      this.message = "Invalid book ID!";
      return;
    }
    
    if (!confirm('Approve this book?')) return;
    
    this.isLoading = true;
    
    // Use the correct Super Admin endpoint
    const url = `${this.superApi}/approve/${bookId}`;
    console.log(`📤 Sending approve request to: ${url}`);
    
    this.http.put(url, {}, { 
      withCredentials: true 
    }).subscribe({
      next: (response: any) => {
        console.log('✅ Book approved successfully:', response);
        this.message = "✅ Book approved successfully!";
        this.isLoading = false;
        
        // Reload data from backend to get fresh data
        this.loadPendingBooks();
        this.loadBooks(true);
      },
      error: (err) => {
        console.error("❌ APPROVE ERROR:", err);
        this.isLoading = false;
        
        if (err.status === 403) {
          this.message = "❌ Permission denied! Only Super Admin can approve books. Please login as Super Admin.";
          console.error("💡 User is not authorized as SUPER_ADMIN");
        } else if (err.status === 400) {
          this.message = "❌ Book is not in PENDING status!";
        } else if (err.status === 404) {
          this.message = "❌ Book not found!";
        } else if (err.status === 0) {
          this.message = "❌ Cannot connect to server. Make sure backend is running.";
        } else {
          this.message = "❌ Failed to approve book: " + (err.error?.message || 'Please try again.');
        }
      }
    });
  }

  // ================= SUPER ADMIN REJECTS BOOK =================
  rejectBook(bookId: number | null | undefined) {
    if (!bookId) {
      this.message = "Invalid book ID!";
      return;
    }
    
    const reason = prompt('Please enter rejection reason:');
    if (reason === null) return;
    
    if (!reason.trim()) {
      this.message = "❌ Rejection reason is required!";
      return;
    }
    
    this.isLoading = true;
    
    const url = `${this.superApi}/reject/${bookId}`;
    console.log(`📤 Sending reject request to: ${url}`);
    
    this.http.put(url, { reason: reason.trim() }, { 
      withCredentials: true 
    }).subscribe({
      next: (response: any) => {
        console.log('❌ Book rejected successfully:', response);
        this.message = "❌ Book rejected!";
        this.isLoading = false;
        this.loadPendingBooks();
        this.loadBooks(true);
      },
      error: (err) => {
        console.error("❌ REJECT ERROR:", err);
        this.isLoading = false;
        
        if (err.status === 403) {
          this.message = "❌ Permission denied! Only Super Admin can reject books.";
        } else if (err.status === 400) {
          this.message = "❌ Book is not in PENDING status!";
        } else if (err.status === 404) {
          this.message = "❌ Book not found!";
        } else {
          this.message = "❌ Failed to reject book: " + (err.error?.message || 'Please try again.');
        }
      }
    });
  }

  // ================= SUPER ADMIN APPROVES DELETE =================
  approveDelete(bookId: number | null | undefined) {
    if (!bookId) {
      this.message = "Invalid book ID!";
      return;
    }
    
    if (!confirm('Approve deletion of this book? This action cannot be undone!')) return;
    
    this.isLoading = true;
    
    const url = `${this.superApi}/approve-delete/${bookId}`;
    console.log(`📤 Sending approve delete request to: ${url}`);
    
    this.http.put(url, {}, { 
      withCredentials: true 
    }).subscribe({
      next: (response: any) => {
        console.log('✅ Book deleted permanently:', response);
        this.message = "✅ Book deleted permanently!";
        this.isLoading = false;
        this.loadPendingDeletions();
        this.loadBooks(true);
      },
      error: (err) => {
        console.error("❌ APPROVE DELETE ERROR:", err);
        this.isLoading = false;
        
        if (err.status === 403) {
          this.message = "❌ Permission denied! Only Super Admin can approve deletions.";
        } else if (err.status === 400) {
          this.message = "❌ Book is not in PENDING_DELETE status!";
        } else {
          this.message = "❌ Failed to approve deletion: " + (err.error?.message || 'Please try again.');
        }
      }
    });
  }

  // ================= SUPER ADMIN REJECTS DELETE =================
  rejectDelete(bookId: number | null | undefined) {
    if (!bookId) {
      this.message = "Invalid book ID!";
      return;
    }
    
    const reason = prompt('Please enter reason for rejecting deletion:');
    if (reason === null) return;
    
    this.isLoading = true;
    
    const url = `${this.superApi}/reject-delete/${bookId}`;
    console.log(`📤 Sending reject delete request to: ${url}`);
    
    this.http.put(url, { reason: reason?.trim() || 'Rejected by Super Admin' }, { 
      withCredentials: true 
    }).subscribe({
      next: (response: any) => {
        console.log('❌ Deletion rejected:', response);
        this.message = "❌ Deletion request rejected! Book restored.";
        this.isLoading = false;
        this.loadPendingDeletions();
        this.loadBooks(true);
      },
      error: (err) => {
        console.error("❌ REJECT DELETE ERROR:", err);
        this.isLoading = false;
        
        if (err.status === 403) {
          this.message = "❌ Permission denied! Only Super Admin can reject deletions.";
        } else {
          this.message = "❌ Failed to reject deletion: " + (err.error?.message || 'Please try again.');
        }
      }
    });
  }

  // ================= SUPER ADMIN APPROVES UPDATE =================
  approveUpdate(bookId: number | null | undefined) {
    if (!bookId) {
      this.message = "Invalid book ID!";
      return;
    }
    
    if (!confirm('Approve this book update?')) return;
    
    this.isLoading = true;
    
    const url = `${this.superApi}/approve-update/${bookId}`;
    console.log(`📤 Sending approve update request to: ${url}`);
    
    this.http.put(url, {}, { 
      withCredentials: true 
    }).subscribe({
      next: (response: any) => {
        console.log('✅ Book update approved:', response);
        this.message = "✅ Book update approved successfully!";
        this.isLoading = false;
        this.loadPendingUpdates();
        this.loadBooks(true);
      },
      error: (err) => {
        console.error("❌ APPROVE UPDATE ERROR:", err);
        this.isLoading = false;
        
        if (err.status === 403) {
          this.message = "❌ Permission denied! Only Super Admin can approve updates.";
        } else {
          this.message = "❌ Failed to approve update: " + (err.error?.message || 'Please try again.');
        }
      }
    });
  }

  // ================= SUPER ADMIN REJECTS UPDATE =================
  rejectUpdate(bookId: number | null | undefined) {
    if (!bookId) {
      this.message = "Invalid book ID!";
      return;
    }
    
    const reason = prompt('Please enter reason for rejecting update:');
    if (reason === null) return;
    
    this.isLoading = true;
    
    const url = `${this.superApi}/reject-update/${bookId}`;
    console.log(`📤 Sending reject update request to: ${url}`);
    
    this.http.put(url, { reason: reason?.trim() || 'Rejected by Super Admin' }, { 
      withCredentials: true 
    }).subscribe({
      next: (response: any) => {
        console.log('❌ Update rejected:', response);
        this.message = "❌ Update request rejected!";
        this.isLoading = false;
        this.loadPendingUpdates();
        this.loadBooks(true);
      },
      error: (err) => {
        console.error("❌ REJECT UPDATE ERROR:", err);
        this.isLoading = false;
        
        if (err.status === 403) {
          this.message = "❌ Permission denied! Only Super Admin can reject updates.";
        } else {
          this.message = "❌ Failed to reject update: " + (err.error?.message || 'Please try again.');
        }
      }
    });
  }

  // ================= ADMIN SUBMITS DELETE REQUEST =================
  submitDeleteBook(bookId: number | null | undefined) {
    if (!bookId) {
      this.message = "Invalid book ID!";
      return;
    }
    
    if (!confirm('Request to delete this book? Super Admin approval required.')) return;
    
    this.isLoading = true;
    
    const url = `${this.api}/submit-delete/${bookId}`;
    console.log(`📤 Sending delete request to: ${url}`);
    
    this.http.post(url, {}, { 
      withCredentials: true 
    }).subscribe({
      next: (response: any) => {
        console.log('📤 Delete request submitted:', response);
        this.message = "📤 Delete request submitted for Super Admin approval!";
        this.isLoading = false;
        this.loadBooks(true);
      },
      error: (err) => {
        console.error("❌ SUBMIT DELETE ERROR:", err);
        this.isLoading = false;
        this.message = "Failed to submit delete request: " + (err.error?.message || 'Please try again.');
      }
    });
  }

  // ================= ADMIN EDITS BOOK =================
  editBook(book: Book) {
    console.log("📝 EDITING BOOK:", book);
    
    this.book = { 
      ...book,
      issued: book.issued || 0,
      available: book.available || 0
    };
    
    if (this.isAdmin && !this.isSuperAdmin && book.approvalStatus === 'APPROVED') {
      this.bookWasApproved = true;
    } else {
      this.bookWasApproved = false;
    }
    
    this.stockActionType = '';
    this.stockSourceType = '';
    this.stock = 0;
    
    const modalElement = document.getElementById('bookModal');
    if (modalElement) {
      const modal = new bootstrap.Modal(modalElement);
      modal.show();
    }
  }
  
  // ================= DELETE BOOK (Super Admin only - direct) =================
  deleteBook(id: number | null | undefined) {
    if (!id) {
      this.message = "Invalid book ID!";
      return;
    }
    
    if (!confirm('Are you sure you want to delete this book?')) return;
    
    this.http.delete(`${this.api}/${id}`, { withCredentials: true }).subscribe({
      next: () => {
        this.message = "🗑️ Book deleted successfully!";
        this.loadBooks(true);
        if (this.isSuperAdmin) {
          this.loadPendingBooks();
          this.loadPendingDeletions();
        }
      },
      error: (err) => {
        console.error("❌ DELETE ERROR:", err);
        this.message = "Failed to delete book!";
      }
    });
  }
  
  // ================= RESET FORM =================
  resetForm() {
    this.book = {
      id: null,
      title: '',
      author: '',
      isbn: '',
      category: '',
      edition: '',
      yearPublished: new Date().getFullYear(),
      status: 'PENDING',
      price: 0,
      stock: 0,
      issued: 0,
      available: 0,
      approvalStatus: 'PENDING',
      submittedBy: this.username,
      submittedAt: null,
      approvedBy: null,
      approvedAt: null,
      rejectionReason: null
    };
    
    this.stockActionType = '';
    this.stockSourceType = '';
    this.stock = 0;
    this.message = '';
    this.bookWasApproved = false;
  }

  getSourceOptions(): string[] {
    if (this.stockActionType === 'ADD') {
      return this.addSources;
    }
    if (this.stockActionType === 'REMOVE') {
      return this.removeSources;
    }
    return [];
  }

  onActionChange() {
    this.stockSourceType = '';
  }
  
  // ================= SCROLL HANDLER FOR INFINITE SCROLL =================
  onScroll(event: any) {
    const element = event.target;
    const atBottom = element.scrollHeight - element.scrollTop <= element.clientHeight + 100;
    if (atBottom) {
      this.loadMoreBooks();
    }
  }

  // ================= CLOSE MODAL AND CLEANUP =================
  closeModal() {
    const modalElement = document.getElementById('bookModal');
    
    if (modalElement) {
      const modal = bootstrap.Modal.getInstance(modalElement);
      if (modal) {
        modal.hide();
      }
    }
    
    setTimeout(() => {
      const backdrop = document.querySelector('.modal-backdrop');
      if (backdrop) {
        backdrop.remove();
      }
      document.body.classList.remove('modal-open');
      document.body.style.overflow = '';
      document.body.style.paddingRight = '';
    }, 100);
  }

  // ================= REFRESH DATA =================
  refreshData() {
    console.log('🔄 Refreshing data from backend...');
    this.message = '🔄 Refreshing data...';
    this.loadBooks(true);
    if (this.isSuperAdmin) {
      this.loadPendingBooks();
      this.loadPendingDeletions();
      this.loadPendingUpdates();
    }
    setTimeout(() => {
      if (this.message === '🔄 Refreshing data...') {
        this.message = '✅ Data refreshed successfully!';
        setTimeout(() => {
          this.message = '';
        }, 2000);
      }
    }, 1000);
  }

  // ================= FILTER BOOKS =================
  filterBooks() {
    if (!this.books || this.books.length === 0) {
      this.filteredBooks = [];
      return;
    }

    const searchTermLower = this.searchTerm.toLowerCase();

    this.filteredBooks = this.books.filter(book => {
      const searchMatch = !this.searchTerm || 
        book.title?.toLowerCase().includes(searchTermLower) ||
        book.author?.toLowerCase().includes(searchTermLower) ||
        book.isbn?.toLowerCase().includes(searchTermLower) ||
        book.category?.toLowerCase().includes(searchTermLower) ||
        book.approvalStatus?.toLowerCase().includes(searchTermLower);

      const statusMatch = !this.statusFilter || 
        book.approvalStatus === this.statusFilter;
      
      return searchMatch && statusMatch;
    });
  }

  // ================= CLEAR SEARCH =================
  clearSearch() {
    this.searchTerm = '';
    this.filterBooks();
  }

  // ================= GET COUNTS =================
  getPendingCount(): number {
    return this.books.filter(b => b.approvalStatus === 'PENDING').length;
  }

  getApprovedCount(): number {
    return this.books.filter(b => b.approvalStatus === 'APPROVED').length;
  }

  getRejectedCount(): number {
    return this.books.filter(b => b.approvalStatus === 'REJECTED').length;
  }

  getPendingDeleteCount(): number {
    return this.books.filter(b => b.approvalStatus === 'PENDING_DELETE').length;
  }

  getPendingUpdateCount(): number {
    return this.books.filter(b => b.approvalStatus === 'PENDING_UPDATE').length;
  }
}