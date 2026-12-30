// Shared by every page (NEWS-DEC-72). It finds out who is here, draws the menu, sends requests to the API, and
// replaces the whole page with the reason when the person is blocked.
const magazine = (() => {
    const ROLE_NAMES = { READER: 'Reader', AUTHOR: 'Author', EDITOR: 'Editor', ADMINISTRATOR: 'Administrator' };

    /** Answers { ok, status, body }. A blocked person's page is replaced, and the caller never hears back. */
    async function api(method, path, body) {
        let response;
        try {
            response = await fetch(path, {
                method,
                headers: body === undefined ? {} : { 'Content-Type': 'application/json' },
                body: body === undefined ? undefined : JSON.stringify(body),
            });
        } catch (unreachable) {
            return { ok: false, status: 0, body: { message: 'The magazine can\'t be reached. Please try again.' } };
        }
        const text = await response.text();
        const answer = { ok: response.ok, status: response.status, body: text ? JSON.parse(text) : null };
        if (response.status === 403 && answer.body && answer.body.code === 'blocked') {
            showBlock(answer.body.message);
            return new Promise(() => {});
        }
        return answer;
    }

    function showBlock(reason) {
        const title = document.createElement('h1');
        title.textContent = 'Your account is blocked';
        const text = document.createElement('p');
        text.textContent = reason;
        const screen = document.createElement('main');
        screen.className = 'blocked';
        screen.append(title, text);
        document.title = 'Blocked';
        document.body.replaceChildren(screen);
    }

    /** The signed-in person, or null for a Visitor. */
    async function whoIsHere() {
        const answer = await api('GET', '/v1/accounts/me');
        return answer.ok ? answer.body : null;
    }

    function link(address, text) {
        const element = document.createElement('a');
        element.href = address;
        element.textContent = text;
        return element;
    }

    function drawMenu(person) {
        const menu = document.querySelector('nav');
        menu.replaceChildren(link('/', 'Home'));
        if (!person) {
            menu.append(link('/accounts/sign-in.html', 'Sign in'), link('/accounts/sign-up.html', 'Sign up'));
            return;
        }
        if (person.roles.includes('ADMINISTRATOR')) {
            menu.append(link('/accounts/administration.html', 'Administration'));
        }
        menu.append(link('/accounts/my-account.html', 'My account'));
    }

    function say(place, text, isError) {
        const message = place.querySelector('.message');
        message.textContent = text;
        message.classList.toggle('error', Boolean(isError));
    }

    function explain(answer) {
        const body = answer.body || {};
        const details = body.details && body.details.length ? ' Missing: ' + body.details.join('; ') + '.' : '';
        return (body.message || body.detail || 'Something went wrong. Please try again.') + details;
    }

    /**
     * Connects the element marked data-action to what it does. The work answers the API's answer; a refusal is
     * explained next to the button, a success calls done.
     */
    function on(action, work, done) {
        const place = document.querySelector('[data-action="' + action + '"]');
        const act = async (event) => {
            event.preventDefault();
            const buttons = place.querySelectorAll('button');
            say(place, '');
            buttons.forEach((button) => { button.disabled = true; });
            try {
                const answer = await work(place, event.submitter);
                if (!answer) {
                    return;
                }
                if (answer.ok) {
                    await done(answer.body, place);
                } else {
                    say(place, explain(answer), true);
                }
            } finally {
                buttons.forEach((button) => { button.disabled = false; });
            }
        };
        place.addEventListener('submit', act);
    }

    function checkedRoles(form) {
        return Array.from(form.querySelectorAll('input[name="roles"]:checked'), (box) => box.value);
    }

    function roleNames(roles) {
        return roles.length ? roles.map((role) => ROLE_NAMES[role]).join(', ') : 'no role';
    }

    /** Every page starts here; the page stays hidden until it is known who is looking at it. */
    async function start(page) {
        const person = await whoIsHere();
        drawMenu(person);
        if (await page(person) !== false) {
            document.querySelector('main').hidden = false;
        }
    }

    return { api, on, say, start, checkedRoles, roleNames };
})();
