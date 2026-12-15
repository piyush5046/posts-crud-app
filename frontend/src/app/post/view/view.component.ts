import { Component, OnInit, signal } from '@angular/core';
import { Post } from '../post';
import { PostService } from '../post.service';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';

@Component({
  imports: [CommonModule, RouterLink],
  selector: 'app-view',
  styleUrl: './view.component.css',
  templateUrl: './view.component.html',
})
export class ViewComponent implements OnInit{
  id!:number;
  post = signal<Post | null>(null);

  constructor(public postService:PostService, private route:ActivatedRoute){}

  ngOnInit(): void {
    this.id=this.route.snapshot.params['postId'];
    this.postService.find(this.id).subscribe((data:Post)=>{this.post.set(data)});
  }
}
