package com.addon.eventplatform.landing;

/**
 * The kinds of landing-page section an organization can add. Each type has its
 * own content shape (stored as JSON) and its own renderer on the public page.
 * Matches the sections listed in the brief, plus HIGHLIGHTS and GALLERY.
 */
public enum SectionType {
    ABOUT,       // { body }
    HIGHLIGHTS,  // { items: [string] }
    SCHEDULE,    // { items: [{ time, title, description }] }
    SPEAKERS,    // { people: [{ name, role, photoUrl, bio }] }
    SPONSORS,    // { sponsors: [{ name, logoUrl, url }] }
    GALLERY,     // { images: [url] }
    VENUE,       // { address, mapUrl, note }
    FAQS,        // { faqs: [{ q, a }] }
    CONTACT      // { email, phone, website, note }
}
