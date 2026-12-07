package Labs.lab5.second;


import com.sun.source.tree.IfTree;

import java.util.*;

class Post {
    // TODO: fields for the post's data
    private String id;
    private String author;
    private String text;

    public Post(String id, String author, String text) {
        // TODO
        this.id=id;
        this.author=author;
        this.text=text;
    }

    public String getId() {
        // TODO
        return id;
    }

    public String getAuthor() {
        // TODO
        return author;
    }

    public String getText() {
        // TODO
        return text;
    }

    public Set<String> getHashtags() {
        Set<String>hashtags=new TreeSet<>();
        String[] textSplitted=text.split("\\s+");
        for(int i=0;i<textSplitted.length;i++){
            if(textSplitted[i].startsWith("#")&&textSplitted[i].length()>1){
                hashtags.add(textSplitted[i].substring(1).toLowerCase());
            }
        }
        return hashtags;
    }

    @Override
    public String toString() {
        // TODO: ID @author: text
        return id+" @" + author + ": " + text;
    }
}

class Feed {
    // TODO: choose a collection for the posts
    private final Map<String,Post>posts=new HashMap<>();

    public boolean addPost(Post post) {
        if(posts.containsKey(post.getId())){
            return false;
        }
        posts.put(post.getId(),post);
        return true;

    }

    public Post findById(String id) {
        if(!posts.containsKey(id)){
            return null;
        }
        Post post=posts.get(id);
        return post;

    }

    public boolean removePost(String id) {
        if(!posts.containsKey(id)){
            return false;
        }

        posts.remove(id);
        return true;

    }

    public int size() {
        // TODO
        return posts.size();
    }

    public Set<String> getAuthors() {
        Set<String>authors=new TreeSet<>();
        for(Post post:posts.values()){
            authors.add(post.getAuthor());
        }
        return authors;
    }

    public Set<String> postsBy(String author) {
        Set<String>postsByAuthor=new TreeSet<>();
        for(Post post:posts.values()){
            if(post.getAuthor().equals(author)){
                postsByAuthor.add(post.getId());
            }

        }
        return postsByAuthor;
    }

    public Map<String, Integer> tagCounts() {
        Map<String,Integer>counts=new TreeMap<>();
        for(Post post:posts.values()){
            for(String tag: post.getHashtags()){
                counts.merge(tag,1,Integer::sum);
            }
        }
        return counts;
    }

    public Set<String> postsWithTag(String tag) {
        Set<String>objavi=new TreeSet<>();
        for(Post post : posts.values()){
                if(post.getHashtags().contains(tag.toLowerCase())){
                    objavi.add(post.getId());
                }
            }

        return objavi;
    }
}