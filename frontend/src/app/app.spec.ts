import { TestBed } from '@angular/core/testing';
import { DOCUMENT } from '@angular/common';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { App } from './app';

describe('App', () => {
  const themeStorageKey = 'posts-crud-app-theme';

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([]), provideHttpClient()],
    })
      .compileComponents();

    const document = TestBed.inject(DOCUMENT);
    document.defaultView?.localStorage.removeItem(themeStorageKey);
    document.documentElement.removeAttribute('data-bs-theme');
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(App);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  it('should render the router outlet', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    await fixture.whenStable();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('router-outlet')).toBeTruthy();
  });

  it('should render the accessible logo link', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    const logo = compiled.querySelector<HTMLImageElement>('.brand-logo');

    expect(logo?.getAttribute('src')).toBe('/posts-logo.svg');
    expect(logo?.getAttribute('alt')).toBe('Posts');
  });

  it('should toggle and persist the dark-mode preference', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    const toggle = fixture.nativeElement.querySelector(
      '[aria-label="Switch to dark mode"]',
    ) as HTMLButtonElement;

    toggle.click();
    fixture.detectChanges();

    const document = TestBed.inject(DOCUMENT);
    expect(fixture.componentInstance.isDarkMode()).toBe(true);
    expect(toggle.getAttribute('aria-pressed')).toBe('true');
    expect(toggle.getAttribute('aria-label')).toBe('Switch to light mode');
    expect(toggle.textContent?.trim()).toBe('');
    expect(toggle.querySelector('svg')?.getAttribute('aria-hidden')).toBe(
      'true',
    );
    expect(document.documentElement.getAttribute('data-bs-theme')).toBe('dark');
    expect(document.defaultView?.localStorage.getItem(themeStorageKey)).toBe(
      'dark',
    );
  });

  it('should restore the saved dark-mode preference', () => {
    const document = TestBed.inject(DOCUMENT);
    document.defaultView?.localStorage.setItem(themeStorageKey, 'dark');

    const fixture = TestBed.createComponent(App);

    expect(fixture.componentInstance.isDarkMode()).toBe(true);
    expect(document.documentElement.getAttribute('data-bs-theme')).toBe('dark');
  });
});
