# Mobile-Dev-Project

## Entity-Relationship Diagram (ERD)
![Entity-Relationship Diagram for our BookReading App (Book & Chapter)](bookReadingApp-ERD.png)

#### Book Table 
- **bookId** is the primary key to uniquely identify each book
- **bookName**, **authorName**, **url** and **bookCoverPath** store essential data about each book
- **lastAccessed** allows tracking when a book was last opened
- **dateAdded** keeps a record of when the book was added to the database

#### Chapter Table
- **chapterId** is the primary key to uniquely identify each chapter 
- **bookId** is a foreign key linking each chapter to its parent book (1-to-many relationship)
- **chapterPath** stores the location of the chapter file 
- **chapterTitle** provides a title for each chapter
- **lastScrollPosition** allows resuming reading from the last scroll position within a chapter

### Schema Rationale
- Each book can have multiple chapters, but each chapter belongs to exactly one book
- We chose this design because it allows efficient queries
- Tracking lastAccessed and lastScrollPosition supports features
- Separating book data and chapter content ensures organization and easier maintenance