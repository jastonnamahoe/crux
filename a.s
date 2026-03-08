    .globl _garble
_garble:
    enter $(16), $0
    nop
    /* $t3 = 0 */
    movq $0, %r10
    movq %r10, -24(%rbp)
    /* $t2 = $t3 */
    movq -24(%rbp), %r10
    movq %r10, -32(%rbp)
    /* $t5 = 0 */
    movq $0, %r10
    movq %r10, -40(%rbp)
    /* $t4 = $t5 */
    movq -40(%rbp), %r10
    movq %r10, -48(%rbp)
    nop
L7:
    nop
    /* $t6 = true */
    movq $1, %r10
    movq %r10, -56(%rbp)
    /* jump $t6 */
    movq -56(%rbp), %r10
    cmp $1, %r10
    je L4
L4:
    nop
    /* $t55 = 0 */
    movq $0, %r10
    movq %r10, -64(%rbp)
    /* $t54 = $t55 */
    movq -64(%rbp), %r10
    movq %r10, -72(%rbp)
    nop
L17:
    nop
    /* $t56 = 0 */
    movq $0, %r10
    movq %r10, -80(%rbp)
    /* $t57 = $t4 != $t56 */
    movq $0, %rax
    movq $1, %r10
    movq -48(%rbp), %r11
    cmp -80(%rbp), %r11
    cmovne %r10, %rax
    movq %rax, -88(%rbp)
    /* jump $t57 */
    movq -88(%rbp), %r10
    cmp $1, %r10
    je null
    nop
    nop
    /* return $t54 */
    movq -72(%rbp), %rax
    leave
    ret
L16:
    nop
    /* $t58 = 2 */
    movq $2, %r10
    movq %r10, -96(%rbp)
    /* $t59 = $t54 * $t58 */
    movq -72(%rbp), %r10
    imulq -96(%rbp), %r10
    movq %r10, -104(%rbp)
    nop
    nop
    /* $t60 = 2 */
    movq $2, %r10
    movq %r10, -112(%rbp)
    /* $t61 = $t2 / $t60 */
    movq -32(%rbp), %rax
    cqto
    idivq -112(%rbp)
    movq %rax, -120(%rbp)
    /* $t62 = 2 */
    movq $2, %r10
    movq %r10, -128(%rbp)
    /* $t63 = $t61 * $t62 */
    movq -120(%rbp), %r10
    imulq -128(%rbp), %r10
    movq %r10, -136(%rbp)
    /* $t64 = $t2 - $t63 */
    movq -32(%rbp), %r10
    subq -136(%rbp), %r10
    movq %r10, -144(%rbp)
    /* $t65 = $t59 + $t64 */
    movq -104(%rbp), %r10
    addq -144(%rbp), %r10
    movq %r10, -152(%rbp)
    /* $t54 = $t65 */
    movq -152(%rbp), %r10
    movq %r10, -72(%rbp)
    nop
    /* $t66 = 2 */
    movq $2, %r10
    movq %r10, -160(%rbp)
    /* $t67 = $t2 / $t66 */
    movq -32(%rbp), %rax
    cqto
    idivq -160(%rbp)
    movq %rax, -168(%rbp)
    /* $t2 = $t67 */
    movq -168(%rbp), %r10
    movq %r10, -32(%rbp)
    nop
    /* $t68 = 1 */
    movq $1, %r10
    movq %r10, -176(%rbp)
    /* $t69 = $t4 - $t68 */
    movq -48(%rbp), %r10
    subq -176(%rbp), %r10
    movq %r10, -184(%rbp)
    /* $t4 = $t69 */
    movq -184(%rbp), %r10
    movq %r10, -48(%rbp)
L1:
    nop
    /* $t7 = 0 */
    movq $0, %r10
    movq %r10, -192(%rbp)
    /* $t8 = $t0 == $t7 */
    movq $0, %rax
    movq $1, %r10
    movq -8(%rbp), %r11
    cmp -192(%rbp), %r11
    cmove %r10, %rax
    movq %rax, -200(%rbp)
    /* jump $t8 */
    movq -200(%rbp), %r10
    cmp $1, %r10
    je null
    /* $t12 = false */
    movq $0, %r10
    movq %r10, -208(%rbp)
L15:
    nop
    /* jump $t12 */
    movq -208(%rbp), %r10
    cmp $1, %r10
    je null
    nop
L14:
    nop
    nop
    nop
    /* $t16 = 2 */
    movq $2, %r10
    movq %r10, -216(%rbp)
    /* $t17 = $t0 / $t16 */
    movq -8(%rbp), %rax
    cqto
    idivq -216(%rbp)
    movq %rax, -224(%rbp)
    /* $t18 = 2 */
    movq $2, %r10
    movq %r10, -232(%rbp)
    /* $t19 = $t17 * $t18 */
    movq -224(%rbp), %r10
    imulq -232(%rbp), %r10
    movq %r10, -240(%rbp)
    /* $t20 = $t0 - $t19 */
    movq -8(%rbp), %r10
    subq -240(%rbp), %r10
    movq %r10, -248(%rbp)
    /* $t14 = $t20 */
    movq -248(%rbp), %r10
    movq %r10, -256(%rbp)
    nop
    nop
    /* $t21 = 2 */
    movq $2, %r10
    movq %r10, -264(%rbp)
    /* $t22 = $t1 / $t21 */
    movq -16(%rbp), %rax
    cqto
    idivq -264(%rbp)
    movq %rax, -272(%rbp)
    /* $t23 = 2 */
    movq $2, %r10
    movq %r10, -280(%rbp)
    /* $t24 = $t22 * $t23 */
    movq -272(%rbp), %r10
    imulq -280(%rbp), %r10
    movq %r10, -288(%rbp)
    /* $t25 = $t1 - $t24 */
    movq -16(%rbp), %r10
    subq -288(%rbp), %r10
    movq %r10, -296(%rbp)
    /* $t15 = $t25 */
    movq -296(%rbp), %r10
    movq %r10, -304(%rbp)
    nop
    /* $t26 = 1 */
    movq $1, %r10
    movq %r10, -312(%rbp)
    /* $t27 = $t14 == $t26 */
    movq $0, %rax
    movq $1, %r10
    movq -256(%rbp), %r11
    cmp -312(%rbp), %r11
    cmove %r10, %rax
    movq %rax, -320(%rbp)
    /* jump $t27 */
    movq -320(%rbp), %r10
    cmp $1, %r10
    je null
    /* $t31 = false */
    movq $0, %r10
    movq %r10, -328(%rbp)
L13:
    nop
    /* jump $t31 */
    movq -328(%rbp), %r10
    cmp $1, %r10
    je null
    nop
    /* $t36 = 0 */
    movq $0, %r10
    movq %r10, -336(%rbp)
    /* $t37 = $t14 == $t36 */
    movq $0, %rax
    movq $1, %r10
    movq -256(%rbp), %r11
    cmp -336(%rbp), %r11
    cmove %r10, %rax
    movq %rax, -344(%rbp)
    /* jump $t37 */
    movq -344(%rbp), %r10
    cmp $1, %r10
    je null
    /* $t41 = false */
    movq $0, %r10
    movq %r10, -352(%rbp)
L12:
    nop
    /* jump $t41 */
    movq -352(%rbp), %r10
    cmp $1, %r10
    je null
    nop
    /* $t46 = 2 */
    movq $2, %r10
    movq %r10, -360(%rbp)
    /* $t47 = $t2 * $t46 */
    movq -32(%rbp), %r10
    imulq -360(%rbp), %r10
    movq %r10, -368(%rbp)
    /* $t2 = $t47 */
    movq -368(%rbp), %r10
    movq %r10, -32(%rbp)
L11:
    nop
L10:
    nop
    nop
    /* $t48 = 2 */
    movq $2, %r10
    movq %r10, -376(%rbp)
    /* $t49 = $t0 / $t48 */
    movq -8(%rbp), %rax
    cqto
    idivq -376(%rbp)
    movq %rax, -384(%rbp)
    /* $t0 = $t49 */
    movq -384(%rbp), %r10
    movq %r10, -8(%rbp)
    nop
    /* $t50 = 2 */
    movq $2, %r10
    movq %r10, -392(%rbp)
    /* $t51 = $t1 / $t50 */
    movq -16(%rbp), %rax
    cqto
    idivq -392(%rbp)
    movq %rax, -400(%rbp)
    /* $t1 = $t51 */
    movq -400(%rbp), %r10
    movq %r10, -16(%rbp)
    nop
    /* $t52 = 1 */
    movq $1, %r10
    movq %r10, -408(%rbp)
    /* $t53 = $t4 + $t52 */
    movq -48(%rbp), %r10
    addq -408(%rbp), %r10
    movq %r10, -416(%rbp)
    /* $t4 = $t53 */
    movq -416(%rbp), %r10
    movq %r10, -48(%rbp)
    nop
L9:
    nop
    /* $t42 = 2 */
    movq $2, %r10
    movq %r10, -424(%rbp)
    /* $t43 = $t2 * $t42 */
    movq -32(%rbp), %r10
    imulq -424(%rbp), %r10
    movq %r10, -432(%rbp)
    /* $t44 = 1 */
    movq $1, %r10
    movq %r10, -440(%rbp)
    /* $t45 = $t43 + $t44 */
    movq -432(%rbp), %r10
    addq -440(%rbp), %r10
    movq %r10, -448(%rbp)
    /* $t2 = $t45 */
    movq -448(%rbp), %r10
    movq %r10, -32(%rbp)
L8:
    nop
    /* $t38 = 1 */
    movq $1, %r10
    movq %r10, -456(%rbp)
    /* $t39 = $t15 == $t38 */
    movq $0, %rax
    movq $1, %r10
    movq -304(%rbp), %r11
    cmp -456(%rbp), %r11
    cmove %r10, %rax
    movq %rax, -464(%rbp)
    /* $t41 = $t39 */
    movq -464(%rbp), %r10
    movq %r10, -352(%rbp)
L6:
    nop
    /* $t32 = 2 */
    movq $2, %r10
    movq %r10, -472(%rbp)
    /* $t33 = $t2 * $t32 */
    movq -32(%rbp), %r10
    imulq -472(%rbp), %r10
    movq %r10, -480(%rbp)
    /* $t34 = 1 */
    movq $1, %r10
    movq %r10, -488(%rbp)
    /* $t35 = $t33 + $t34 */
    movq -480(%rbp), %r10
    addq -488(%rbp), %r10
    movq %r10, -496(%rbp)
    /* $t2 = $t35 */
    movq -496(%rbp), %r10
    movq %r10, -32(%rbp)
L5:
    nop
    /* $t28 = 0 */
    movq $0, %r10
    movq %r10, -504(%rbp)
    /* $t29 = $t15 == $t28 */
    movq $0, %rax
    movq $1, %r10
    movq -304(%rbp), %r11
    cmp -504(%rbp), %r11
    cmove %r10, %rax
    movq %rax, -512(%rbp)
    /* $t31 = $t29 */
    movq -512(%rbp), %r10
    movq %r10, -328(%rbp)
L3:
    /* $t13 = true */
    movq $1, %r10
    movq %r10, -520(%rbp)
    /* jump $t13 */
    movq -520(%rbp), %r10
    cmp $1, %r10
    je L14
L2:
    nop
    /* $t9 = 0 */
    movq $0, %r10
    movq %r10, -528(%rbp)
    /* $t10 = $t1 == $t9 */
    movq $0, %rax
    movq $1, %r10
    movq -16(%rbp), %r11
    cmp -528(%rbp), %r11
    cmove %r10, %rax
    movq %rax, -536(%rbp)
    /* $t12 = $t10 */
    movq -536(%rbp), %r10
    movq %r10, -208(%rbp)
    leave
    ret
    .globl _main
_main:
    enter $(0), $0
    nop
    /* $t1 = 0 */
    movq $0, %r10
    movq %r10, -8(%rbp)
    /* $t0 = $t1 */
    movq -8(%rbp), %r10
    movq %r10, -16(%rbp)
L19:
    nop
    /* $t2 = 40 */
    movq $40, %r10
    movq %r10, -24(%rbp)
    /* $t3 = $t0 < $t2 */
    movq $0, %rax
    movq $1, %r10
    movq -16(%rbp), %r11
    cmp -24(%rbp), %r11
    cmovl %r10, %rax
    movq %rax, -32(%rbp)
    /* jump $t3 */
    movq -32(%rbp), %r10
    cmp $1, %r10
    je null
    nop
L18:
    /* $t5 = call Symbol(readChar:func(TypeList()):int) () */
    call _readChar
    movq %rax, -40(%rbp)
    /* $t4 = $t5 */
    movq -40(%rbp), %r10
    movq %r10, -48(%rbp)
    nop
    /* $t6 = 7 */
    movq $7, %r10
    movq %r10, -56(%rbp)
    nop
    /* $t7 = $t6 + $t0 */
    movq -56(%rbp), %r10
    addq -16(%rbp), %r10
    movq %r10, -64(%rbp)
    /* $t8 = call Symbol(garble:func(TypeList(int, int)):int) ($t4$t7) */
    movq -48(%rbp), %rdi
    movq -64(%rbp), %rsi
    call _garble
    movq %rax, -72(%rbp)
    /* $t9 = call Symbol(printChar:func(TypeList(int)):void) ($t8) */
    movq -72(%rbp), %rdi
    call _printChar
    movq %rax, -80(%rbp)
    nop
    /* $t10 = 1 */
    movq $1, %r10
    movq %r10, -88(%rbp)
    /* $t11 = $t0 + $t10 */
    movq -16(%rbp), %r10
    addq -88(%rbp), %r10
    movq %r10, -96(%rbp)
    /* $t0 = $t11 */
    movq -96(%rbp), %r10
    movq %r10, -16(%rbp)
    leave
    ret
