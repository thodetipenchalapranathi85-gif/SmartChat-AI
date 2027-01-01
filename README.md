**SmartChat AI** is a Java-based AI chatbot powered by the Google Gemini API. It provides an interactive chat interface where users can ask questions, upload images, identify errors, and receive AI-generated suggestions.

## ✨ Features

- **AI Chat:** Ask questions and receive AI-generated responses.
- **Image Analysis:** Upload images and screenshots for AI analysis.
- **Error Detection:** Identify visible coding mistakes and get suggestions for corrections.
- **Chat History:** Automatically save and reopen previous conversations.
- **New Chat:** Start a fresh conversation whenever needed.
- **Clear Chat:** Clear the current conversation.
- **Simple Interface:** User-friendly desktop application built with Java Swing.

## 🛠️ Technologies Used

- Java
- Java Swing (GUI)
- Google Gemini API
- Java HTTP Client
- JSON
- File Handling
- Base64 Encoding

## 📂 Project Structure

```text
SmartChat-AI/
│
├── Main.java
├── ChatWindow.java
├── AIService.java
├── ChatHistory.java
├── .gitignore
├── README.md
└── LICENSE
```

## ⚙️ Requirements

- JDK 17 or later
- Internet connection
- Google Gemini API key
- Visual Studio Code or another Java IDE

## 🚀 How to Run

**1. Clone the repository**

```bash
git clone https://github.com/thodetipenchalapranathi85-gif/SmartChat-AI.git
```

**2. Open the project folder**

```bash
cd SmartChat-AI
```

**3. Set your Gemini API key**

In Windows PowerShell:

```powershell
[Environment]::SetEnvironmentVariable("GEMINI_API_KEY", "YOUR_API_KEY", "User")
```

Replace `YOUR_API_KEY` with your own Gemini API key. Restart the terminal after setting it.

**4. Compile the Java files**

```bash
javac Main.java ChatWindow.java AIService.java ChatHistory.java
```

**5. Run the application**

```bash
java Main
```

## 🖼️ Image Analysis

Users can attach PNG, JPG, JPEG, or WEBP images and ask SmartChat AI to analyze their contents.

For example:
- Upload a screenshot of a coding error.
- Ask the chatbot to identify the mistake.
- Receive an explanation and suggested correction.

## 💾 Chat History

Previous conversations are stored locally in a folder named `SmartChatHistory` inside the user's home directory.

No SQL database is required.

**Note:** Conversation text and attachment filenames are saved locally. Uploaded image files themselves are not saved as part of the chat history.

## 🔐 API Key Security

The Gemini API key is read from the `GEMINI_API_KEY` environment variable.

Never upload your actual API key, passwords, or other confidential information to GitHub.

## 🎯 Project Objective

The objective of SmartChat AI is to develop a simple AI-powered desktop chatbot that combines natural-language conversations and image analysis in one application.

## 👩‍💻 Developer

Developed as a personal project using Java and Google Gemini API.

---

**SmartChat AI – Your Personal AI Assistant.**
