# Tempo: Product Requirements Document (PRD)

*2026-12-08*

## Purpose and Problem

The app analyzes the athlete, builds a personal training plan and lets friends prepare for a target race together. Focus: running, cycling, swimming and some strength training.

The project has two goals: personal use by its owner, and serving as a portfolio project in software development.

Two main gaps in existing apps:

- They do not analyze the user well enough to build a personal plan.
- There is no way to prepare for a target race with friends while seeing and motivating each other's progress.

## Target Users

The audience grows in three stages as the product matures:

1. The project owner (Huawei Watch Fit 3 and iPhone 14)
2. Friends (who may use different devices)
3. Everyone (if the product becomes good enough)

## Core Features

| Feature | What the user can do |
|---|---|
| Workout log | Enters a workout manually or imports it from a file, and views the history |
| Race calendar | Adds a target race and sees the time remaining |
| Progress analysis | Tracks totals, pace and weight progress, consistency, weekly load, records and heart rate. Analyzes sport-specific values when data exists (cadence, power and FTP, SWOLF) |
| Training plan | Gets a personal plan based on history and improvement goal (a target race is not required) |
| Social and challenges | Prepares for the same goal with friends and compares progress |
| Nutrition | Creates a nutrition plan and receives reminders |

## Release Plan

A mobile-friendly web app comes first; a mobile app follows later.

| Release | Audience | Content |
|---|---|---|
| V1 | Project owner | Workout log, race calendar, basic analysis |
| V2 | Project owner | Personal training plan |
| V3 | Friends | Social features and challenges |
| V4 | Everyone | Nutrition, mobile app, live GPS tracking |

## Devices and Data Sources

The app is not tied to a single watch brand. Data from every source is converted into a common workout format.

- V1: manual entry and file upload.
- Mobile release: phone GPS, Apple Health and Android Health Connect.
- Mobile release goal: a workout on the watch is uploaded to the app automatically once it syncs to the phone (not required for V1).
- Later: brand-specific services as needed.

Known constraints:

- Huawei Health on iPhone [can export exercise data to Apple Health](https://www.kidastudios.com/apps/70-bpm/guides/huawei-apple-health-heart-rate.html). A web app cannot read Apple Health directly.
- The Strava API [requires a paid subscription](https://communityhub.strava.com/insider-journal-9/an-update-to-our-developer-program-13428). It [does not allow showing a user's data to others or using it in AI](https://appsforstrava.com/blog/strava-developer-program-changes-2026). It is therefore not used as a primary data source.

## Success Criteria

- V1: the project owner tests the app for 4 weeks and logs all workouts.
- V2: at least 70% of a 4-week plan is completed.
- V3: at least 3 friends complete a challenge.

## Open Questions

- [ ] Which data passes from Huawei Health to Apple Health: distance, heart rate, route, swim laps?
- [ ] The personal plan will combine rules and AI. The division of work and the method will be examined in the TDD.
