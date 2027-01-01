import HeroSection from '../components/home/HeroSection';
import FeatureStrip from '../components/home/FeatureStrip';
import MenuCategories from '../components/home/MenuCategories';
import SignatureDishes from '../components/home/SignatureDishes';
import StorySection from '../components/home/StorySection';
import OfferBanner from '../components/home/OfferBanner';
import ExperienceSection from '../components/home/ExperienceSection';
import BranchSection from '../components/home/BranchSection';
import TestimonialSection from '../components/home/TestimonialSection';
import CTASection from '../components/home/CTASection';

function Home() {
    return (
        <>
            <HeroSection />
            <FeatureStrip />
            <MenuCategories />
            <SignatureDishes />
            <StorySection />
            <OfferBanner />
            <ExperienceSection />
            <BranchSection />
            <TestimonialSection />
            <CTASection />
        </>
    );
}

export default Home;