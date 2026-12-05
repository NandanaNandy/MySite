"""Build the static copy for GitHub Pages, which cannot run the Java contact API."""
import pathlib
import shutil

src = pathlib.Path("src/main/resources/static")
out = pathlib.Path("target/pages")
shutil.rmtree(out, ignore_errors=True)
shutil.copytree(src, out)

# Swap the form for an email link.
page = out / "index.html"
html = page.read_text(encoding="utf-8")
start = html.index('<form id="contact-form">')
end = html.index("</form>") + len("</form>")
note = ('<div><p>Have a role or a project in mind?</p>'
        '<p><a class="btn btn--primary" href="mailto:nandanadhandapani.ai@gmail.com">Email me</a></p></div>')
page.write_text(html[:start] + note + html[end:], encoding="utf-8")

# Drop the form handling from the script; keep the animations.
script = out / "js" / "site.js"
js = script.read_text(encoding="utf-8")
script.write_text(js[js.index("// Content is visible"):], encoding="utf-8")
