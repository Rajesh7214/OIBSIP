# Python Task 1 — Voice Assistant (Beginner Tier)

A Python-based voice assistant that listens to microphone commands using **SpeechRecognition** and responds with **pyttsx3** text-to-speech.

## Features Checklist
- [x] Captures spoken voice input via `speech_recognition` (microphone)
- [x] Responds to `"Hello"` (or `"hi"` / `"hey"`) with a predefined greeting
- [x] Tells the current **time** and **date** on request
- [x] Performs a Google **web search** for a user-specified topic (opens default browser)
- [x] Graceful error handling for unrecognized speech (`UnknownValueError`), silence timeout, missing mic, or unavailable service (`RequestError`)
- [x] Text-to-speech feedback using `pyttsx3` for all responses
- [x] Optional `--text` mode to test commands via keyboard if no microphone is attached

## Files
- `voice_assistant.py` — Main assistant class and CLI entry point
- `requirements.txt` — Required Python packages (`SpeechRecognition`, `pyttsx3`, `PyAudio`)

## How to Run
```bash
pip install -r requirements.txt
python voice_assistant.py
```

To test without a microphone:
```bash
python voice_assistant.py --text
```

### Example Commands
- `Hello`
- `What time is it?`
- `What is today's date?`
- `Search Python tutorials`
- `Exit`

## Screenshots / Demo
*(Add terminal output screenshot or demo link here before final submission.)*
