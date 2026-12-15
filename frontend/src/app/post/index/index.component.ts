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
  constructor(public postService: PostService){}

  ngOnInit(): void {
    this.postService.getAll().subscribe({
      next: (posts: Post[]) => {
        this.posts.set(posts);
        this.isLoading.set(false);
      },
      error: (error: unknown) => {
        this.errorMessage.set(String(error));
        this.isLoading.set(false);
      },
    });
  }

  deletePost(id:number){
    this.errorMessage.set('');
    this.postService.delete(id).subscribe({
      next: () => {
        this.posts.update(posts => posts.filter(post => post.id !== id));
      },
      error: (error: unknown) => {
        this.errorMessage.set(String(error));
      },
    });
  }
}
