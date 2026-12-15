import { Component, OnInit, signal } from '@angular/core';
import { Post } from '../post';
import { PostService } from '../post.service';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
  imports: [CommonModule,RouterLink],
  selector: 'app-index',
  styleUrl: './index.component.css',
  templateUrl: './index.component.html',
})
export class IndexComponent implements OnInit{
  posts = signal<Post[]>([]);
  isLoading = signal(true);
  errorMessage = signal('');
  currentPage = signal(0);
  totalPages = signal(0);
  totalElements = signal(0);
  readonly pageSize = 10;

  constructor(public postService: PostService){}

  ngOnInit(): void {
    this.loadPosts();
  }

  loadPosts(page = this.currentPage()): void {
    this.isLoading.set(true);
    this.errorMessage.set('');
    this.postService.getAll(page, this.pageSize).subscribe({
      next: response => {
        this.posts.set(response.content);
        this.currentPage.set(response.number);
        this.totalPages.set(response.totalPages);
        this.totalElements.set(response.totalElements);
        this.isLoading.set(false);
      },
      error: (error: unknown) => {
        this.errorMessage.set(String(error));
        this.isLoading.set(false);
      },
    });
  }

  goToPage(page: number): void {
    if (page < 0 || page >= this.totalPages() || page === this.currentPage()) {
      return;
    }
    this.loadPosts(page);
  }

  deletePost(id: number): void {
    this.errorMessage.set('');
    this.postService.delete(id).subscribe({
      next: () => {
        const pageAfterDelete =
          this.posts().length === 1 && this.currentPage() > 0
            ? this.currentPage() - 1
            : this.currentPage();
        this.loadPosts(pageAfterDelete);
      },
      error: (error: unknown) => {
        this.errorMessage.set(String(error));
      },
    });
  }
}
