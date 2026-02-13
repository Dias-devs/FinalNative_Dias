# QA Log – LoveWall

1) Book search timed out (OpenLibrary)  
Fix: Correct RTDB region URL + show retry + timeouts.

2) Switching accounts broke private endpoints  
Fix: Restart sync listeners on auth changes using authStateFlow().

3) Hateful input caused positive book suggestions  
Fix: Detect unsafe words and disable book suggestions (null auto-inserts "kindness").

4) Infinite loading during posting when network fails  
Fix: Always set isLoading=false in catch/finally + friendly error message.

5) Search list flashed blank during paging  
Fix: Keep items visible during loading/error (itemsSoFar) + pagination tuning.