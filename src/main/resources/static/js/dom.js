/**
 * Creates an element with properties, attributes and children. Text is never read as HTML, so it is
 * the safe way to show data.
 */
export function el(tag, properties = {}, ...children) {
    const element = document.createElement(tag);
    for (const [name, value] of Object.entries(properties)) {
        if (name in element) {
            element[name] = value;
        } else {
            element.setAttribute(name, value);
        }
    }
    element.append(...children.filter(child => child !== null && child !== undefined));
    return element;
}
