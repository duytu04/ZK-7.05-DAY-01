import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../shared/api.service';

@Component({
  selector: 'app-uploader',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './uploader.component.html',
  styleUrls: ['./uploader.component.css']
})
export class UploaderComponent {
  title = '';
  referenceNumber = '';
  type: 'OUTGOING' | 'INCOMING' = 'OUTGOING';
  files: File[] = [];
  uploading = false;
  message = '';

  constructor(private readonly api: ApiService) {}

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (!input.files) {
      return;
    }
    this.files = Array.from(input.files);
  }

  submit(): void {
    if (!this.title || !this.referenceNumber || this.files.length === 0) {
      this.message = 'Please provide document title, number and at least one file.';
      return;
    }
    const formData = new FormData();
    const documentPayload = {
      title: this.title,
      referenceNumber: this.referenceNumber,
      type: this.type,
      content: 'Uploaded from Angular console',
      keywords: 'angular,upload'
    };
    formData.append('document', new Blob([JSON.stringify(documentPayload)], { type: 'application/json' }));
    this.files.forEach(file => formData.append('attachments', file, file.name));
    this.uploading = true;
    this.api.uploadDocument(formData).subscribe({
      next: () => {
        this.message = 'Upload successful';
        this.reset();
      },
      error: err => {
        this.message = 'Upload failed: ' + (err?.message ?? 'Unknown error');
        this.uploading = false;
      },
      complete: () => this.uploading = false
    });
  }

  private reset(): void {
    this.title = '';
    this.referenceNumber = '';
    this.type = 'OUTGOING';
    this.files = [];
  }
}
