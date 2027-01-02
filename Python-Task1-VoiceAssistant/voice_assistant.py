"""Python Task 1 — Voice Assistant (Beginner Tier).

Supports:
- Microphone voice input via SpeechRecognition
- Text-to-speech responses via pyttsx3
- Greeting ("Hello" / "Hi" / "Hey")
- Current time and date queries
- Web search (opens default browser with search query)
- Graceful error handling when voice is not understood or service is unreachable
- Optional '--text' flag to test commands using keyboard input without a microphone
"""

import argparse
from datetime import datetime
import sys
from urllib.parse import quote_plus
import webbrowser

try:
    import pyttsx3
except ImportError:
    pyttsx3 = None

try:
    import speech_recognition as sr
except ImportError:
    sr = None


class VoiceAssistant:
    """Beginner-tier voice assistant handling greetings, date/time, and web searches."""

    def __init__(self, text_mode: bool = False) -> None:
        self.text_mode = text_mode
        self.engine = self._init_tts()
        self.recognizer = sr.Recognizer() if (sr is not None and not text_mode) else None

    def _init_tts(self):
        if pyttsx3 is None:
            print("[Note] pyttsx3 is not installed; responses will be printed only.")
            return None
        try:
            engine = pyttsx3.init()
            engine.setProperty("rate", 170)
            return engine
        except Exception as exc:
            print(f"[Note] Could not initialize TTS engine ({exc}); using text output only.")
            return None

    def speak(self, message: str) -> None:
        """Output response both as text and via pyttsx3 speech synthesis."""
        print(f"Assistant: {message}")
        if self.engine is not None:
            try:
                self.engine.say(message)
                self.engine.runAndWait()
            except Exception as exc:
                print(f"[TTS Warning] {exc}")

    def listen(self, prompt: str = "Listening...") -> str:
        """Capture spoken input from the microphone (or read from stdin in --text mode)."""
        if self.text_mode:
            try:
                return input("You: ").strip().lower()
            except (EOFError, KeyboardInterrupt):
                return "exit"

        if sr is None or self.recognizer is None:
            raise RuntimeError(
                "SpeechRecognition is not installed. Run 'pip install -r requirements.txt' "
                "or start with '--text' mode."
            )

        print(f"\n[{prompt}]")
        try:
            with sr.Microphone() as source:
                self.recognizer.adjust_for_ambient_noise(source, duration=0.5)
                audio = self.recognizer.listen(source, timeout=5, phrase_time_limit=8)
        except sr.WaitTimeoutError:
            self.speak("I did not hear anything. Please try speaking again.")
            return ""
        except OSError as exc:
            self.speak("Microphone not accessible. Please check your audio device.")
            print(f"[Audio Error] {exc}")
            return ""

        try:
            text = self.recognizer.recognize_google(audio)
            print(f"You said: {text}")
            return text.strip().lower()
        except sr.UnknownValueError:
            self.speak("Sorry, I could not understand that. Could you please repeat?")
            return ""
        except sr.RequestError as exc:
            self.speak("Sorry, the speech recognition service is unavailable right now.")
            print(f"[Service Error] {exc}")
            return ""

    def handle_command(self, command: str) -> bool:
        """Process a single command string. Returns False to exit the loop."""
        if not command:
            return True

        # Exit commands
        if any(word in command for word in ("exit", "quit", "goodbye", "stop", "bye")):
            self.speak("Goodbye! Have a great day.")
            return False

        # Greeting
        if any(greet in command.split() for greet in ("hello", "hi", "hey")):
            self.speak("Hello! I am your Oasis Voice Assistant. How can I help you today?")
            return True

        # Current time
        if "time" in command:
            now_time = datetime.now().strftime("%I:%M %p").lstrip("0")
            self.speak(f"The current time is {now_time}.")
            return True

        # Current date
        if "date" in command or "today" in command or "day is it" in command:
            today = datetime.now().strftime("%A, %B %d, %Y")
            self.speak(f"Today is {today}.")
            return True

        # Web search
        if "search" in command or "look up" in command:
            query = self._extract_search_query(command)
            if not query:
                self.speak("What would you like me to search for?")
                query = self.listen("Listening for search topic...")
            if query:
                url = f"https://www.google.com/search?q={quote_plus(query)}"
                self.speak(f"Searching Google for {query}.")
                webbrowser.open(url)
            else:
                self.speak("No search topic provided. Please try again.")
            return True

        # Help fallback
        if "help" in command:
            self.speak(
                "You can say hello, ask for the time, ask for the date, "
                "say search followed by a topic, or say exit to quit."
            )
            return True

        self.speak(
            "Sorry, I didn't recognize that command. You can say hello, ask for the time or date, "
            "or ask me to search for a topic."
        )
        return True

    @staticmethod
    def _extract_search_query(command: str) -> str:
        for trigger in ("search google for ", "search for ", "look up ", "search "):
            if trigger in command:
                return command.split(trigger, 1)[1].strip()
        return ""

    def run(self) -> None:
        self.speak(
            "Voice assistant ready! Say hello, ask for the time or date, "
            "say search followed by a topic, or say exit to stop."
        )
        running = True
        while running:
            command = self.listen()
            running = self.handle_command(command)


def main() -> None:
    parser = argparse.ArgumentParser(description="Oasis Infobyte Python Task 1 — Voice Assistant")
    parser.add_argument(
        "--text",
        action="store_true",
        help="Run with keyboard input instead of microphone (useful for testing without a mic).",
    )
    args = parser.parse_args()

    try:
        assistant = VoiceAssistant(text_mode=args.text)
        assistant.run()
    except RuntimeError as exc:
        print(f"Error: {exc}", file=sys.stderr)
        sys.exit(1)
    except KeyboardInterrupt:
        print("\nAssistant stopped by user.")


if __name__ == "__main__":
    main()
