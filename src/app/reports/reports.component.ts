import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import jsPDF from 'jspdf';
import html2canvas from 'html2canvas';

import { Document, Packer, Paragraph, Table, TableRow, TableCell, WidthType } from 'docx';
import { saveAs } from 'file-saver';

import { ReportService, BorrowReport } from '../services/reports.service';

@Component({
  selector: 'app-reports',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './reports.component.html',
  styleUrls: ['./reports.component.css']
})
export class ReportsComponent implements OnInit {

  borrowReports: BorrowReport[] = [];

  // 🎯 filters
  fromDate = '';
  toDate = '';
  status = '';

  constructor(private reportService: ReportService) {}

  ngOnInit(): void {
    this.loadReports();
  }

  // =========================
  // 📡 LOAD FROM BACKEND
  // =========================
  loadReports() {
    this.reportService
      .getBorrowReports(this.fromDate, this.toDate, this.status)
      .subscribe({
  next: (data: BorrowReport[]) => {
    this.borrowReports = data;
    console.log("this is the borrow dataaa"+this.borrowReports)
  },
  error: (err: any) => {
    console.error('Error loading reports', err);
  }
});
  }

  // =========================
  // 🔍 APPLY FILTER (BACKEND CALL)
  // =========================
  applyFilter() {
    this.loadReports();
  }

  // =========================
  // 🔄 RESET FILTER
  // =========================
  resetFilter() {
    this.fromDate = '';
    this.toDate = '';
    this.status = '';
    this.loadReports();
  }

  // =========================
  // 📄 PDF EXPORT
  // =========================
  downloadPDF() {
    const data = document.getElementById('reportTable');
    if (!data) return;

    html2canvas(data).then(canvas => {
      const imgWidth = 190;
      const imgHeight = (canvas.height * imgWidth) / canvas.width;

      const pdf = new jsPDF('p', 'mm', 'a4');
      pdf.addImage(canvas.toDataURL('image/png'), 'PNG', 10, 10, imgWidth, imgHeight);
      pdf.save('borrow-report.pdf');
    });
  }

  // =========================
  // 📄 WORD EXPORT
  // =========================
  async downloadWord() {

    const rows = this.borrowReports.map(
      item =>
        new TableRow({
          children: [
            new TableCell({ children: [new Paragraph(item.user)] }),
            new TableCell({ children: [new Paragraph(item.book)] }),
            new TableCell({ children: [new Paragraph(item.date)] }),
            new TableCell({ children: [new Paragraph(item.status)] }),
          ],
        })
    );
  
    const doc = new Document({
      sections: [
        {
          children: [
            new Paragraph({ text: "Borrow Report", heading: "Heading1" }),
            new Table({
              width: { size: 100, type: WidthType.PERCENTAGE }, // ← ADD THIS LINE ONLY
              rows: [
                new TableRow({
                  children: [
                    new TableCell({ children: [new Paragraph("User")] }),
                    new TableCell({ children: [new Paragraph("Book")] }),
                    new TableCell({ children: [new Paragraph("Date")] }),
                    new TableCell({ children: [new Paragraph("Status")] }),
                  ],
                }),
                ...rows
              ],
            }),
          ],
        },
      ],
    });
  
    const blob = await Packer.toBlob(doc);
    saveAs(blob, 'borrow-report.docx');
  }
}