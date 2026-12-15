import { Component, OnInit } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { PostService } from '../post.service';
import { Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';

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
      body: new FormControl('',[Validators.required])
    });
  }
  
  get f(){
    return this.form.controls;
  }

  submit(){
    this.postService.create(this.form.value).subscribe(()=>{
      this.router.navigateByUrl('post/index');
    });
  }
}
