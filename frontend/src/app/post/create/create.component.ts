import { Component, OnInit } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { PostService } from '../post.service';
import { Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { parsePostTags, postTagsError } from '../post';

@Component({
  imports: [CommonModule, RouterLink, ReactiveFormsModule],
  selector: 'app-create',
  styleUrl: './create.component.css',
  templateUrl: './create.component.html',
})
export class CreateComponent implements OnInit
{
  form!:FormGroup;
  constructor(public postService:PostService, private router:Router){}

  ngOnInit(): void {
    this.form=new FormGroup({
      title: new FormControl('',[Validators.required]),
      body: new FormControl('',[Validators.required]),
      tags: new FormControl('')
    });
  }
  
  get f(){
    return this.form.controls;
  }

  get tagsError(): string {
    return postTagsError(this.form.controls['tags'].value ?? '');
  }

  submit(){
    if (this.form.invalid || this.tagsError) {
      this.form.markAllAsTouched();
      return;
    }
    const { tags, ...post } = this.form.getRawValue();
    this.postService.create({ ...post, tags: parsePostTags(tags ?? '') }).subscribe(()=>{
      this.router.navigateByUrl('post/index');
    });
  }
}
