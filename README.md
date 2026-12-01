# KanaDojo

I built KanaDojo for my Grade 12 Information Technology Practical Assessment Task in 2026. It brings together two of my interests, programming and learning Japanese. The app helps beginners learn the 46 basic hiragana characters and test how well they recognise them.

## How it works

- Study the hiragana characters in the learning section.
- Take a 20-question quiz with a mix of multiple-choice and typed answers.
- Get feedback after each answer.
- View the scoreboard to see total scores and accuracy across quizzes.

## How I built it

I developed the desktop interface in Java Swing using NetBeans. I used Microsoft Access to store user records and quiz totals, and UCanAccess to run SQL queries from Java.

## A problem I solved

During testing, I noticed that the scoreboard sometimes showed 0% accuracy even when a player had answered questions correctly. I traced the problem to integer division, which dropped the decimal part of the result. I changed the calculation to preserve the decimal value before converting it to a percentage.
