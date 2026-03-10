    .globl _garble
_garble:
    enter $544, $0
    movq %rdi, -8(%rbp)
    movq %rsi, -16(%rbp)
    nop
    movq $0, %r10
    movq %r10, -24(%rbp)
    movq -24(%rbp), %r10
    movq %r10, -32(%rbp)
    movq $0, %r10
    movq %r10, -40(%rbp)
    movq -40(%rbp), %r10
    movq %r10, -48(%rbp)
    nop
L7:
    nop
    movq $1, %r10
    movq %r10, -56(%rbp)
    movq -56(%rbp), %r10
    cmp $1, %r10
    je L4
L4:
    nop
    movq $0, %r10
    movq %r10, -112(%rbp)
    movq -112(%rbp), %r10
    movq %r10, -120(%rbp)
    nop
L17:
    nop
    movq $0, %r10
    movq %r10, -128(%rbp)
    movq $0, %rax
    movq $1, %r10
    movq -48(%rbp), %r11
    cmp -128(%rbp), %r11
    cmovne %r10, %rax
    movq %rax, -136(%rbp)
    movq -136(%rbp), %r10
    cmp $1, %r10
    je null
    nop
    nop
    movq -120(%rbp), %rax
L16:
    nop
    movq $2, %r10
    movq %r10, -144(%rbp)
    movq -120(%rbp), %r10
    imulq -144(%rbp), %r10
    movq %r10, -152(%rbp)
    nop
    nop
    movq $2, %r10
    movq %r10, -160(%rbp)
    movq -32(%rbp), %rax
    cqto
    idivq -160(%rbp)
    movq %rax, -168(%rbp)
    movq $2, %r10
    movq %r10, -176(%rbp)
    movq -168(%rbp), %r10
    imulq -176(%rbp), %r10
    movq %r10, -184(%rbp)
    movq -32(%rbp), %r10
    subq -184(%rbp), %r10
    movq %r10, -192(%rbp)
    movq -152(%rbp), %r10
    addq -192(%rbp), %r10
    movq %r10, -200(%rbp)
    movq -200(%rbp), %r10
    movq %r10, -120(%rbp)
    nop
    movq $2, %r10
    movq %r10, -208(%rbp)
    movq -32(%rbp), %rax
    cqto
    idivq -208(%rbp)
    movq %rax, -216(%rbp)
    movq -216(%rbp), %r10
    movq %r10, -32(%rbp)
    nop
    movq $1, %r10
    movq %r10, -224(%rbp)
    movq -48(%rbp), %r10
    subq -224(%rbp), %r10
    movq %r10, -232(%rbp)
    movq -232(%rbp), %r10
    movq %r10, -48(%rbp)
    jmp L17
L1:
    nop
    movq $0, %r10
    movq %r10, -64(%rbp)
    movq $0, %rax
    movq $1, %r10
    movq -8(%rbp), %r11
    cmp -64(%rbp), %r11
    cmove %r10, %rax
    movq %rax, -72(%rbp)
    movq -72(%rbp), %r10
    cmp $1, %r10
    je null
    movq $0, %r10
    movq %r10, -96(%rbp)
L15:
    nop
    movq -96(%rbp), %r10
    cmp $1, %r10
    je null
    nop
L14:
    nop
    nop
    nop
    movq $2, %r10
    movq %r10, -240(%rbp)
    movq -8(%rbp), %rax
    cqto
    idivq -240(%rbp)
    movq %rax, -248(%rbp)
    movq $2, %r10
    movq %r10, -256(%rbp)
    movq -248(%rbp), %r10
    imulq -256(%rbp), %r10
    movq %r10, -264(%rbp)
    movq -8(%rbp), %r10
    subq -264(%rbp), %r10
    movq %r10, -272(%rbp)
    movq -272(%rbp), %r10
    movq %r10, -280(%rbp)
    nop
    nop
    movq $2, %r10
    movq %r10, -288(%rbp)
    movq -16(%rbp), %rax
    cqto
    idivq -288(%rbp)
    movq %rax, -296(%rbp)
    movq $2, %r10
    movq %r10, -304(%rbp)
    movq -296(%rbp), %r10
    imulq -304(%rbp), %r10
    movq %r10, -312(%rbp)
    movq -16(%rbp), %r10
    subq -312(%rbp), %r10
    movq %r10, -320(%rbp)
    movq -320(%rbp), %r10
    movq %r10, -328(%rbp)
    nop
    movq $1, %r10
    movq %r10, -336(%rbp)
    movq $0, %rax
    movq $1, %r10
    movq -280(%rbp), %r11
    cmp -336(%rbp), %r11
    cmove %r10, %rax
    movq %rax, -344(%rbp)
    movq -344(%rbp), %r10
    cmp $1, %r10
    je null
    movq $0, %r10
    movq %r10, -368(%rbp)
L13:
    nop
    movq -368(%rbp), %r10
    cmp $1, %r10
    je null
    nop
    movq $0, %r10
    movq %r10, -456(%rbp)
    movq $0, %rax
    movq $1, %r10
    movq -280(%rbp), %r11
    cmp -456(%rbp), %r11
    cmove %r10, %rax
    movq %rax, -464(%rbp)
    movq -464(%rbp), %r10
    cmp $1, %r10
    je null
    movq $0, %r10
    movq %r10, -488(%rbp)
L12:
    nop
    movq -488(%rbp), %r10
    cmp $1, %r10
    je null
    nop
    movq $2, %r10
    movq %r10, -528(%rbp)
    movq -32(%rbp), %r10
    imulq -528(%rbp), %r10
    movq %r10, -536(%rbp)
    movq -536(%rbp), %r10
    movq %r10, -32(%rbp)
L11:
    nop
L10:
    nop
    nop
    movq $2, %r10
    movq %r10, -408(%rbp)
    movq -8(%rbp), %rax
    cqto
    idivq -408(%rbp)
    movq %rax, -416(%rbp)
    movq -416(%rbp), %r10
    movq %r10, -8(%rbp)
    nop
    movq $2, %r10
    movq %r10, -424(%rbp)
    movq -16(%rbp), %rax
    cqto
    idivq -424(%rbp)
    movq %rax, -432(%rbp)
    movq -432(%rbp), %r10
    movq %r10, -16(%rbp)
    nop
    movq $1, %r10
    movq %r10, -440(%rbp)
    movq -48(%rbp), %r10
    addq -440(%rbp), %r10
    movq %r10, -448(%rbp)
    movq -448(%rbp), %r10
    movq %r10, -48(%rbp)
    nop
    jmp L7
L9:
    nop
    movq $2, %r10
    movq %r10, -496(%rbp)
    movq -32(%rbp), %r10
    imulq -496(%rbp), %r10
    movq %r10, -504(%rbp)
    movq $1, %r10
    movq %r10, -512(%rbp)
    movq -504(%rbp), %r10
    addq -512(%rbp), %r10
    movq %r10, -520(%rbp)
    movq -520(%rbp), %r10
    movq %r10, -32(%rbp)
    jmp L11
L8:
    nop
    movq $1, %r10
    movq %r10, -472(%rbp)
    movq $0, %rax
    movq $1, %r10
    movq -328(%rbp), %r11
    cmp -472(%rbp), %r11
    cmove %r10, %rax
    movq %rax, -480(%rbp)
    movq -480(%rbp), %r10
    movq %r10, -488(%rbp)
    jmp L12
L6:
    nop
    movq $2, %r10
    movq %r10, -376(%rbp)
    movq -32(%rbp), %r10
    imulq -376(%rbp), %r10
    movq %r10, -384(%rbp)
    movq $1, %r10
    movq %r10, -392(%rbp)
    movq -384(%rbp), %r10
    addq -392(%rbp), %r10
    movq %r10, -400(%rbp)
    movq -400(%rbp), %r10
    movq %r10, -32(%rbp)
    jmp L10
L5:
    nop
    movq $0, %r10
    movq %r10, -352(%rbp)
    movq $0, %rax
    movq $1, %r10
    movq -328(%rbp), %r11
    cmp -352(%rbp), %r11
    cmove %r10, %rax
    movq %rax, -360(%rbp)
    movq -360(%rbp), %r10
    movq %r10, -368(%rbp)
    jmp L13
L3:
    movq $1, %r10
    movq %r10, -104(%rbp)
    movq -104(%rbp), %r10
    cmp $1, %r10
    je L14
    jmp L14
    jmp L4
L2:
    nop
    movq $0, %r10
    movq %r10, -80(%rbp)
    movq $0, %rax
    movq $1, %r10
    movq -16(%rbp), %r11
    cmp -80(%rbp), %r11
    cmove %r10, %rax
    movq %rax, -88(%rbp)
    movq -88(%rbp), %r10
    movq %r10, -96(%rbp)
    jmp L15
    leave
    ret
    .globl _main
_main:
    enter $96, $0
    nop
    movq $0, %r10
    movq %r10, -8(%rbp)
    movq -8(%rbp), %r10
    movq %r10, -16(%rbp)
L19:
    nop
    movq $40, %r10
    movq %r10, -24(%rbp)
    movq $0, %rax
    movq $1, %r10
    movq -16(%rbp), %r11
    cmp -24(%rbp), %r11
    cmovl %r10, %rax
    movq %rax, -32(%rbp)
    movq -32(%rbp), %r10
    cmp $1, %r10
    je null
    nop
L18:
    call _readChar
    movq %rax, -40(%rbp)
    movq -40(%rbp), %r10
    movq %r10, -48(%rbp)
    nop
    movq $7, %r10
    movq %r10, -56(%rbp)
    nop
    movq -56(%rbp), %r10
    addq -16(%rbp), %r10
    movq %r10, -64(%rbp)
    movq -48(%rbp), %rdi
    movq -64(%rbp), %rsi
    call _garble
    movq %rax, -72(%rbp)
    movq -72(%rbp), %rdi
    call _printChar
    movq %rax, -80(%rbp)
    nop
    movq $1, %r10
    movq %r10, -88(%rbp)
    movq -16(%rbp), %r10
    addq -88(%rbp), %r10
    movq %r10, -96(%rbp)
    movq -96(%rbp), %r10
    movq %r10, -16(%rbp)
    jmp L19
    leave
    ret
