package com.mkobit.libraryexample

import spock.lang.Specification
import spock.lang.Unroll

class SemVerSpec extends Specification {

    @Unroll
    def "bumps #version to #major, #minor, or #patch"() {
        given:
        def parsed = SemVer.parse(version)

        expect:
        parsed.bumpMajor().toString() == major
        parsed.bumpMinor().toString() == minor
        parsed.bumpPatch().toString() == patch

        where:
        version || major    | minor     | patch
        'v0.0.0' || 'v1.0.0' | 'v0.1.0'  | 'v0.0.1'
        '1.2.3' || 'v2.0.0' | 'v1.3.0'  | 'v1.2.4'
        'v1.9.9' || 'v2.0.0' | 'v1.10.0' | 'v1.9.10'
    }

    @Unroll
    def "#lower is lower than #higher"() {
        expect:
        SemVer.parse(lower).compareTo(SemVer.parse(higher)) < 0
        SemVer.parse(higher).compareTo(SemVer.parse(lower)) > 0

        where:
        lower    | higher
        'v1.2.3' | 'v1.2.4'
        'v1.9.0' | 'v1.10.0'
        'v1.9.9' | 'v2.0.0'
    }
}
