# ASCENDBOOK: Book Reading App

## Overview
This Android app is a book reading application that allows users to read, search or listen to books using Text-to-Speech (TTS). The TTS playback is synchronized with the current chapter and scroll position and users can control playback with play, pause and stop buttons in the reading screen. The app comes with three already available books and users can also download additional books by entering a URL.

The app adapts to different screen sizes: on compact screens, a Bottom Navigation Bar is used for navigation, while medium-sized screens display a Navigation Rail and larger screens use a Navigation Drawer. Users can navigate between chapters using horizontal scrolling and read within a chapter with vertical scrolling. The user interface includes theming to ensure a good visuals in both light and dark mode.

There is a search feature that allows users to locate keywords or phrases within a book. Search results are displayed as snippets showing some text before and after each match. Clicking on a search result automatically navigates the user to the corresponding chapter and scroll position.

![alt text](image.png)

![alt text](image-1.png)



## Setup Instructions
- Clone the repository: git clone https://gitlab.com/dawson-cst-cohort-2026/511/section2/David-Janelle-Yan-Chi/mobile-dev-project.git
- Open the project in Android Studio
- Build and run the app on the emulator or on a physical Android device

<br>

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