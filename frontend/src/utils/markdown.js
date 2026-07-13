import { marked } from 'marked'
import hljs from 'highlight.js'

marked.setOptions({
  breaks: true,
  gfm: true,
})

const renderer = new marked.Renderer()

renderer.code = (code, language) => {
  let highlighted
  try {
    highlighted = language
      ? hljs.highlight(code, { language, ignoreIllegals: true }).value
      : hljs.highlightAuto(code).value
  } catch (e) {
    highlighted = code.replace(/</g, '&lt;').replace(/>/g, '&gt;')
  }

  return `<div class="my-3 rounded-lg overflow-hidden border border-gray-600 bg-gray-950">
    <div class="flex items-center justify-between bg-gray-800 px-4 py-2 border-b border-gray-700">
      <span class="text-xs font-mono text-gray-300">${language || 'text'}</span>
      <button class="copy-btn px-2 py-1 text-xs bg-blue-600 hover:bg-blue-700 text-white rounded transition-colors" data-code="${encodeURIComponent(code)}">
        Copy
      </button>
    </div>
    <pre class="p-4 overflow-x-auto m-0 bg-gray-950"><code class="text-sm text-gray-100 font-mono leading-relaxed">${highlighted}</code></pre>
  </div>`
}

renderer.codespan = (code) => {
  return `<code class="bg-gray-200 dark:bg-gray-800 px-1 py-0.5 rounded text-sm">${code}</code>`
}

renderer.link = (href, title, text) => {
  return `<a href="${href}" target="_blank" rel="noopener noreferrer" class="text-blue-600 dark:text-blue-400 hover:underline">${text}</a>`
}

marked.setOptions({ renderer })

export const renderMarkdown = (text) => {
  return marked(text)
}

export const copyToClipboard = (text) => {
  navigator.clipboard.writeText(text)
}

export const formatTime = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
}

export const formatDate = (dateString) => {
  const date = new Date(dateString)
  const today = new Date()
  const yesterday = new Date(today)
  yesterday.setDate(yesterday.getDate() - 1)

  if (date.toDateString() === today.toDateString()) {
    return 'Today'
  }
  if (date.toDateString() === yesterday.toDateString()) {
    return 'Yesterday'
  }

  return date.toLocaleDateString()
}
