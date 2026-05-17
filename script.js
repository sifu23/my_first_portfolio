// jQuery Script for Portfolio Website

$(document).ready(function() {
    
    // Navbar scroll effect
    $(window).scroll(function() {
        if ($(this).scrollTop() > 50) {
            $('.navbar').addClass('scrolled');
        } else {
            $('.navbar').removeClass('scrolled');
        }
    });
    
    // Smooth scrolling for navigation links
    $('a[href^="#"]').on('click', function(e) {
        e.preventDefault();
        
        var target = this.hash;
        var $target = $(target);
        
        $('html, body').stop().animate({
            'scrollTop': $target.offset().top - 70
        }, 800, 'swing', function() {
            window.location.hash = target;
        });
    });
    
    // Update active nav link on scroll
    $(window).on('scroll', function() {
        var scrollPos = $(document).scrollTop() + 100;
        
        $('nav ul li a').each(function() {
            var currLink = $(this);
            var refElement = $(currLink.attr('href'));
            
            if (refElement.length && refElement.position().top <= scrollPos && refElement.position().top + refElement.height() > scrollPos) {
                $('nav ul li a').removeClass('active');
                currLink.addClass('active');
            }
        });
    });
    
    // Project filtering
    $('.filter-btn').on('click', function() {
        // Remove active class from all buttons
        $('.filter-btn').removeClass('active');
        
        // Add active class to clicked button
        $(this).addClass('active');
        
        var filterValue = $(this).data('filter');
        
        if (filterValue === 'all') {
            // Show all projects
            $('.project-item').fadeIn(500);
        } else {
            // Hide all projects
            $('.project-item').hide();
            
            // Show projects with matching category
            $('.project-item[data-category="' + filterValue + '"]').fadeIn(500);
        }
    });
    
    // Contact form submission
    $('#contactForm').on('submit', function(e) {
        e.preventDefault();
        
        // Get form values
        var name = $('#name').val();
        var email = $('#email').val();
        var subject = $('#subject').val();
        var message = $('#message').val();
        
        // Simple validation
        if (name === '' || email === '' || subject === '' || message === '') {
            showAlert('Please fill in all fields.', 'danger');
            return;
        }
        
        // Email validation
        var emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        if (!emailRegex.test(email)) {
            showAlert('Please enter a valid email address.', 'danger');
            return;
        }
        
        // In a real application, you would send the form data to a server here
        // For this demo, we'll just show a success message
        
        // Show loading state
        var submitBtn = $(this).find('button[type="submit"]');
        var originalText = submitBtn.text();
        submitBtn.text('Sending...').prop('disabled', true);
        
        // Simulate API call
        setTimeout(function() {
            // Show success message
            showAlert('Your message has been sent successfully! I will get back to you soon.', 'success');
            
            // Reset form
            $('#contactForm')[0].reset();
            
            // Reset button
            submitBtn.text(originalText).prop('disabled', false);
        }, 1500);
    });
    
    // Function to show alert messages
    function showAlert(message, type) {
        // Remove any existing alerts
        $('.alert').remove();
        
        // Create alert element
        var alertClass = 'alert-' + type;
        var alertHtml = '<div class="alert ' + alertClass + ' alert-dismissible fade show" role="alert">' +
                        message +
                        '<button type="button" class="btn-close" data-bs-dismiss="alert"></button>' +
                        '</div>';
        
        // Insert alert before the form
        $('#contactForm').before(alertHtml);
        
        // Auto-remove alert after 5 seconds
        setTimeout(function() {
            $('.alert').alert('close');
        }, 5000);
    }
    
    // Skill progress bar animation on scroll
    $(window).on('scroll', function() {
        $('.progress-bar').each(function() {
            var elementPos = $(this).offset().top;
            var topOfWindow = $(window).scrollTop();
            var windowHeight = $(window).height();
            
            if (elementPos < topOfWindow + windowHeight - 100) {
                // Animate width from 0 to the actual width
                var width = $(this).css('width');
                $(this).css('width', '0');
                
                $(this).animate({
                    width: width
                }, 1500);
            }
        });
    });
    
    // Initialize tooltips
    $('[data-bs-toggle="tooltip"]').tooltip();
    
    // Animate elements on scroll
    function animateOnScroll() {
        $('.skill-item, .project-card').each(function() {
            var elementPos = $(this).offset().top;
            var topOfWindow = $(window).scrollTop();
            var windowHeight = $(window).height();
            
            if (elementPos < topOfWindow + windowHeight - 100) {
                $(this).addClass('fade-in');
            }
        });
    }
    
    // Run on load and scroll
    animateOnScroll();
    $(window).on('scroll', animateOnScroll);
    
    // Social media link hover effects
    $('footer a').hover(
        function() {
            $(this).css('transform', 'translateY(-3px)');
        },
        function() {
            $(this).css('transform', 'translateY(0)');
        }
    );
    
    // Initialize with navbar scrolled if page is not at top
    if ($(window).scrollTop() > 50) {
        $('.navbar').addClass('scrolled');
    }
});