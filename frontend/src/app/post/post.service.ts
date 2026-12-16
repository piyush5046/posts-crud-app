import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { catchError, Observable, throwError } from 'rxjs';
import { Post } from './post';

export interface PostPage {
    content: Post[];
    number: number;
    size: number;
    totalElements: number;
    totalPages: number;
    first: boolean;
    last: boolean;
}

export type PostSort = 'NEWEST' | 'TITLE_ASC';

@Injectable({providedIn:'root'})
export class PostService {
    private apiURL = 'http://localhost:8080/api';
    httpOptions={headers:new HttpHeaders({'Content-Type': 'application/json'})};

    constructor(private httpClient:HttpClient){}

    getAll(page: number, size: number, search: string, sort: PostSort): Observable<PostPage> {
        const params = new HttpParams()
            .set('page', page)
            .set('size', size)
            .set('search', search)
            .set('sort', sort);
        return this.httpClient.get<PostPage>(this.apiURL + '/posts', { params })
            .pipe(catchError(this.errorHandler));
    }

    create(post: Omit<Post, 'id'>): Observable<Post> {
        return this.httpClient.post<Post>(this.apiURL + '/posts', post, this.httpOptions)
            .pipe(catchError(this.errorHandler));
    }

    find(id: number): Observable<Post> {
    return this.httpClient.get<Post>(this.apiURL + '/posts/' + id).pipe(catchError(this.errorHandler));
    }

    update(id: number, post: Post): Observable<Post> {
    return this.httpClient.put<Post>(this.apiURL + '/posts/' + id, post, this.httpOptions)
      .pipe(catchError(this.errorHandler));
    }

    delete(id: number) {
    return this.httpClient.delete(this.apiURL + '/posts/' + id, this.httpOptions)
      .pipe(catchError(this.errorHandler));
  }

  errorHandler(error: any) {
    let errorMessage = '';
    if (error.error instanceof ErrorEvent) {
      errorMessage = error.error.message;
    } else {
      errorMessage = `Error Code: ${error.status}\nMessage: ${error.message}`;
    }
    return throwError(() => errorMessage);
  }
}
