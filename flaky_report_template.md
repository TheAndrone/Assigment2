# Flaky Test Report

**Name:** 
Andrejs Sizovs, 
Dmitry Savelyev

## Flaky Test 1

**Test name:** `de.seuhd.worldcup.WorldCupTest#standings are stable when multiple teams tie on all criteria`

**Root cause:**

Teams are ranked based on points and goal difference, and goals scored. The code sorts entries of an IdentityHashMap. If all criteria are the same, then entry that was first in IdentityHashMap will remain the first, which is non-deterministic. Sometimes the order is as expected, sometimes not.

**Fix:**

I added another sorting criteria - team name. If points, GD and goals scored are the same, then teams get sorted by their names alphabetically.
This makes the sorting deterministic, hence the flaky test is fixed.
A better fix would be scoring by fair play (need yellow and red card history) or by FIFA ranking, which would need too many changes here.


## Flaky Test 2

**Test name:** `de.seuhd.worldcup.FileBettingServiceTest#fresh service has no bet`

**Root cause:**
`save bets to the shared file` test saves 3 bets to a shared bet file. But `fresh service has no bets` test checks if a freshly created bet file has no bets. Both tests are executed in random order. If `fresh service has no bets` is executed after saving bets, the shared file will not be empty, and test fails.

**Fix:**
Add a BeforeEach and AfterEach hook that deletes the shared file before and after each test. This ensures that each test starts with a fresh shared file, and there are no dependencies between tests.

## Flaky Test 3

**Test name:** `de.seuhd.worldcup.FileBettingServiceTest#test file betting with threads`

**Root cause:**
Race condition. Both threads use the same betting service at the same time and place bets.
Example: Thread 1 reads file, thread 2 reads the same file. Thread 2 makes and edit and overwrites file. Thread 1 makes edit and overwrites file, discarding changes made by thread 2.



**Fix:**
Add `@Synchronized` decorator to `FileBettingService.placeBet` method. That ensures that only one thread at a time can run placeBet on the same FileBettingService instance.

## Flaky Test 4

**Test name:** `de.seuhd.worldcup.WorldCupTest#load json from network`

**Root cause:**
The test performs a real network request and depends on external connectivity. It fails when latency exceeds 300ms.

**Fix:**
Replace real network access with a fake fetcher that returns a local json as an InputStream.

## Flaky Test 5

**Test name:** `de.seuhd.worldcup.WorldCupTest#evaluate returns zero when no bets are placed`

**Root cause:**
Before every test `resetBets()` is called due to @BeforeTest decorator. That, however, does not clear the `BettingService.cachedResult`. After some tests are executed, the cachedResult is left in a stale state and it does not correspond to the empty state.

**Fix:**
Reset cachedResult to null inside BettingService.clear().


# Note
Reported flaky tests 3-5 failed in 100% of runs. However, as the description states there are exactly 5 flaky tests, I assume they were supposed to be the flaky tests. I can imagine situations where they could pass theoretically. However, they failed in 100/100 cases. 