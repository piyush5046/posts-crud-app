import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Post } from '../post';
import { PostService } from '../post.service';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';

@Component({
  imports: [CommonModule, RouterLink, ReactiveFormsModule],
  selector: 'app-edit',
  styleUrl: './edit.component.css',
  templateUrl: './edit.component.html',
})
export class EditComponent implements OnInit {
  id = 0;
  post = signal<Post | null>(null);
  isLoading = signal(true);
  isSaving = signal(false);
  errorMessage = signal('');
  form = new FormGroup({
    title: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    body: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
  });

  constructor(public postService: PostService, private route: ActivatedRoute, private router: Router) {}

  ngOnInit(): void {
    this.id = Number(this.route.snapshot.paramMap.get('postId'));
    if (!Number.isSafeInteger(this.id) || this.id < 1) {
      this.errorMessage.set('Invalid post ID.');
      this.isLoading.set(false);
      return;
    }

    this.postService.find(this.id).subscribe({
      next: (post: Post) => {
        this.post.set(post);
        this.form.patchValue({ title: post.title, body: post.body });
        this.isLoading.set(false);
      },
      error: (error: unknown) => {
        this.errorMessage.set(String(error));
        this.isLoading.set(false);
      },
    });
  }

  get f() {
    return this.form.controls;
  }

  submit(): void {
    if (!this.post() || this.form.invalid || this.isSaving()) {
      this.form.markAllAsTouched();
      return;
    }

    this.isSaving.set(true);
    this.errorMessage.set('');
    const updatedPost: Post = { id: this.id, ...this.form.getRawValue() };

    this.postService.update(this.id, updatedPost).subscribe({
      next: () => {
        this.router.navigateByUrl('/post/index');
      },
      error: (error: unknown) => {
        this.errorMessage.set(String(error));
        this.isSaving.set(false);
      },
    });
  }
}
