export interface Post {
    id:number;
    title:string;
    body:string;
    tags:string[];
}

export function parsePostTags(input: string): string[] {
    const uniqueTags = new Map<string, string>();
    input.split(',').map(tag => tag.trim()).filter(Boolean).forEach(tag => {
        const key = tag.toLocaleLowerCase();
        if (!uniqueTags.has(key)) {
            uniqueTags.set(key, tag);
        }
    });
    return [...uniqueTags.values()];
}

export function postTagsError(input: string): string {
    const tags = parsePostTags(input);
    if (tags.length > 10) {
        return 'Use no more than 10 unique tags.';
    }
    if (tags.some(tag => tag.length > 30)) {
        return 'Each tag must be 30 characters or fewer.';
    }
    return '';
}
